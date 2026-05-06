package com.xzy.kb.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xzy.kb.config.KbProperties;
import com.xzy.kb.entity.KbChunk;
import com.xzy.kb.entity.KbDocument;
import com.xzy.kb.entity.KbEmbedding;
import com.xzy.kb.enums.DocumentStatus;
import com.xzy.kb.exception.BusinessException;
import com.xzy.kb.llm.LlmClient;
import com.xzy.kb.mapper.KbChunkMapper;
import com.xzy.kb.mapper.KbDocumentMapper;
import com.xzy.kb.mapper.KbEmbeddingMapper;
import com.xzy.kb.parser.DocumentParser;
import com.xzy.kb.service.DocumentIndexService;
import com.xzy.kb.util.TextChunk;
import com.xzy.kb.util.TextChunker;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

@Service
public class DocumentIndexServiceImpl implements DocumentIndexService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIndexServiceImpl.class);

    private final KbDocumentMapper documentMapper;
    private final KbChunkMapper chunkMapper;
    private final KbEmbeddingMapper embeddingMapper;
    private final List<DocumentParser> parsers;
    private final KbProperties kbProperties;
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    public DocumentIndexServiceImpl(
            KbDocumentMapper documentMapper,
            KbChunkMapper chunkMapper,
            KbEmbeddingMapper embeddingMapper,
            List<DocumentParser> parsers,
            KbProperties kbProperties,
            LlmClient llmClient,
            ObjectMapper objectMapper,
            TransactionTemplate transactionTemplate) {
        this.documentMapper = documentMapper;
        this.chunkMapper = chunkMapper;
        this.embeddingMapper = embeddingMapper;
        this.parsers = parsers;
        this.kbProperties = kbProperties;
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.transactionTemplate = transactionTemplate;
    }

    @Async("kbTaskExecutor")
    @Override
    public void indexDocument(Long documentId) {
        KbDocument document = documentMapper.selectById(documentId);
        if (document == null) {
            return;
        }

        updateDocumentStatus(documentId, DocumentStatus.PARSING, 0, null);
        try {
            cleanupDocumentIndex(documentId);

            DocumentParser parser = selectParser(document.getOriginalFileName());
            Path path = Paths.get(document.getFilePath());
            String text = parser.parse(path);
            if (!StringUtils.hasText(text)) {
                throw new BusinessException("文档解析结果为空");
            }

            List<TextChunk> chunks = TextChunker.split(
                    text,
                    kbProperties.getChunkTokenSize(),
                    kbProperties.getChunkOverlapTokens());
            if (chunks.isEmpty()) {
                throw new BusinessException("文档切分结果为空");
            }

            for (TextChunk chunk : chunks) {
                saveChunkAndEmbedding(document, chunk);
            }
            updateDocumentStatus(documentId, DocumentStatus.READY, chunks.size(), null);
        } catch (Exception ex) {
            log.error("文档索引失败，documentId={}", documentId, ex);
            cleanupDocumentIndex(documentId);
            updateDocumentStatus(documentId, DocumentStatus.FAILED, 0, truncateError(ex.getMessage()));
        }
    }

    private void saveChunkAndEmbedding(KbDocument document, TextChunk textChunk) {
        LocalDateTime now = LocalDateTime.now();
        List<Double> vector = llmClient.embed(textChunk.content());

        KbChunk chunk = new KbChunk();
        chunk.setDocumentId(document.getId());
        chunk.setChunkIndex(textChunk.index());
        chunk.setContent(textChunk.content());
        chunk.setTokenCount(textChunk.tokenCount());
        chunk.setSource(document.getOriginalFileName() + " #chunk-" + textChunk.index());
        chunk.setCreatedAt(now);
        chunk.setUpdatedAt(now);

        KbEmbedding embedding = new KbEmbedding();
        embedding.setModel(llmClient.embeddingModel());
        embedding.setDimension(vector.size());
        embedding.setVectorJson(toJson(vector));
        embedding.setCreatedAt(now);
        embedding.setUpdatedAt(now);

        transactionTemplate.executeWithoutResult(status -> {
            chunkMapper.insert(chunk);
            if (chunk.getId() == null) {
                throw new BusinessException("保存文档片段失败：未获取到片段ID");
            }
            embedding.setChunkId(chunk.getId());
            embeddingMapper.insert(embedding);
        });
    }

    private DocumentParser selectParser(String fileName) {
        return parsers.stream()
                .filter(parser -> parser.supports(fileName))
                .findFirst()
                .orElseThrow(() -> new BusinessException("不支持的文档格式：" + fileName));
    }

    private void cleanupDocumentIndex(Long documentId) {
        transactionTemplate.executeWithoutResult(status -> {
            List<KbChunk> oldChunks = chunkMapper.selectList(Wrappers.<KbChunk>lambdaQuery()
                    .eq(KbChunk::getDocumentId, documentId));
            List<Long> oldChunkIds = oldChunks.stream().map(KbChunk::getId).collect(Collectors.toList());
            if (!oldChunkIds.isEmpty()) {
                embeddingMapper.delete(Wrappers.<KbEmbedding>lambdaQuery().in(KbEmbedding::getChunkId, oldChunkIds));
            }
            chunkMapper.delete(Wrappers.<KbChunk>lambdaQuery().eq(KbChunk::getDocumentId, documentId));
        });
    }

    private void updateDocumentStatus(
            Long documentId,
            DocumentStatus status,
            Integer chunkCount,
            String errorMessage) {
        documentMapper.update(null, Wrappers.<KbDocument>lambdaUpdate()
                .eq(KbDocument::getId, documentId)
                .set(KbDocument::getStatus, status.name())
                .set(KbDocument::getChunkCount, chunkCount)
                .set(KbDocument::getErrorMessage, errorMessage)
                .set(KbDocument::getUpdatedAt, LocalDateTime.now()));
    }

    private String toJson(List<Double> vector) {
        try {
            return objectMapper.writeValueAsString(vector);
        } catch (JsonProcessingException ex) {
            throw new BusinessException("序列化向量失败", ex);
        }
    }

    private String truncateError(String message) {
        if (!StringUtils.hasText(message)) {
            return "未知错误";
        }
        return message.length() <= 1000 ? message : message.substring(0, 1000);
    }
}
