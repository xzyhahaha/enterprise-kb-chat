package com.xzy.kb.service.impl;

import com.xzy.kb.exception.BusinessException;
import com.xzy.kb.mapper.KbEmbeddingMapper;
import com.xzy.kb.service.RetrievedChunk;
import com.xzy.kb.service.VectorSearchService;
import com.xzy.kb.util.VectorUtils;
import com.xzy.kb.vo.EmbeddingChunkRow;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MysqlJsonVectorSearchService implements VectorSearchService {

    private static final TypeReference<List<Double>> DOUBLE_LIST_TYPE = new TypeReference<>() {
    };

    private final KbEmbeddingMapper embeddingMapper;
    private final ObjectMapper objectMapper;

    public MysqlJsonVectorSearchService(KbEmbeddingMapper embeddingMapper, ObjectMapper objectMapper) {
        this.embeddingMapper = embeddingMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<RetrievedChunk> search(List<Double> queryVector, int topK) {
        if (queryVector == null || queryVector.isEmpty()) {
            return List.of();
        }

        // 第一版直接全量扫描 READY 文档的向量，数据量大后替换为专业向量库。
        return embeddingMapper.selectReadyEmbeddingRows().stream()
                .map(row -> toRetrievedChunk(row, queryVector))
                .sorted(Comparator.comparingDouble(RetrievedChunk::score).reversed())
                .limit(Math.max(1, topK))
                .toList();
    }

    private RetrievedChunk toRetrievedChunk(EmbeddingChunkRow row, List<Double> queryVector) {
        try {
            List<Double> vector = objectMapper.readValue(row.getVectorJson(), DOUBLE_LIST_TYPE);
            double score = VectorUtils.cosineSimilarity(queryVector, vector);
            return new RetrievedChunk(
                    row.getDocumentId(),
                    row.getDocumentName(),
                    row.getChunkId(),
                    row.getChunkIndex(),
                    row.getContent(),
                    row.getSource(),
                    score);
        } catch (JsonProcessingException ex) {
            throw new BusinessException("解析数据库中的向量 JSON 失败，chunkId=" + row.getChunkId(), ex);
        }
    }
}
