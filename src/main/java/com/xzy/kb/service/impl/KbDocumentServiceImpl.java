package com.xzy.kb.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xzy.kb.config.KbProperties;
import com.xzy.kb.entity.KbChunk;
import com.xzy.kb.entity.KbDocument;
import com.xzy.kb.entity.KbEmbedding;
import com.xzy.kb.enums.DocumentStatus;
import com.xzy.kb.exception.BusinessException;
import com.xzy.kb.mapper.KbChunkMapper;
import com.xzy.kb.mapper.KbDocumentMapper;
import com.xzy.kb.mapper.KbEmbeddingMapper;
import com.xzy.kb.service.DocumentIndexService;
import com.xzy.kb.service.KbDocumentService;
import com.xzy.kb.vo.DocumentVO;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class KbDocumentServiceImpl extends ServiceImpl<KbDocumentMapper, KbDocument> implements KbDocumentService {

    private static final Logger log = LoggerFactory.getLogger(KbDocumentServiceImpl.class);
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "doc", "docx", "xls", "xlsx");

    private final KbProperties kbProperties;
    private final DocumentIndexService documentIndexService;
    private final KbChunkMapper chunkMapper;
    private final KbEmbeddingMapper embeddingMapper;

    public KbDocumentServiceImpl(
            KbProperties kbProperties,
            DocumentIndexService documentIndexService,
            KbChunkMapper chunkMapper,
            KbEmbeddingMapper embeddingMapper) {
        this.kbProperties = kbProperties;
        this.documentIndexService = documentIndexService;
        this.chunkMapper = chunkMapper;
        this.embeddingMapper = embeddingMapper;
    }

    @Override
    public DocumentVO upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String originalFileName = sanitizeFileName(file.getOriginalFilename());
        String extension = getExtension(originalFileName);
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 PDF、Word、Excel 文件");
        }

        Path storageDir = prepareStorageDir();
        String storedFileName = UUID.randomUUID() + "." + extension;
        Path storedPath = storageDir.resolve(storedFileName).normalize();

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, storedPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("保存上传文件失败", ex);
        }

        LocalDateTime now = LocalDateTime.now();
        KbDocument document = new KbDocument();
        document.setOriginalFileName(originalFileName);
        document.setStoredFileName(storedFileName);
        document.setFilePath(storedPath.toAbsolutePath().toString());
        document.setFileType(extension);
        document.setFileSize(file.getSize());
        document.setStatus(DocumentStatus.PENDING.name());
        document.setChunkCount(0);
        document.setCreatedAt(now);
        document.setUpdatedAt(now);
        save(document);

        // 上传接口立即返回，解析和向量化在后台线程中执行。
        documentIndexService.indexDocument(document.getId());
        return DocumentVO.from(document);
    }

    @Override
    public List<DocumentVO> listDocuments() {
        return list(Wrappers.<KbDocument>lambdaQuery()
                        .orderByDesc(KbDocument::getCreatedAt))
                .stream()
                .map(DocumentVO::from)
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long id) {
        KbDocument document = getById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        List<KbChunk> chunks = chunkMapper.selectList(Wrappers.<KbChunk>lambdaQuery()
                .eq(KbChunk::getDocumentId, id));
        List<Long> chunkIds = chunks.stream().map(KbChunk::getId).collect(Collectors.toList());
        if (!chunkIds.isEmpty()) {
            embeddingMapper.delete(Wrappers.<KbEmbedding>lambdaQuery()
                    .in(KbEmbedding::getChunkId, chunkIds));
        }
        chunkMapper.delete(Wrappers.<KbChunk>lambdaQuery().eq(KbChunk::getDocumentId, id));
        removeById(id);

        // 文件删除失败不回滚数据库，避免本地文件状态影响业务删除。
        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException ex) {
            log.warn("删除本地文件失败，documentId={}, path={}", id, document.getFilePath(), ex);
        }
    }

    private Path prepareStorageDir() {
        try {
            Path dir = Paths.get(kbProperties.getStoragePath()).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            return dir;
        } catch (IOException ex) {
            throw new BusinessException("创建上传目录失败", ex);
        }
    }

    private String sanitizeFileName(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            throw new BusinessException("文件名不能为空");
        }
        String cleanPath = StringUtils.cleanPath(originalFilename);
        return Paths.get(cleanPath).getFileName().toString();
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new BusinessException("文件缺少扩展名");
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }
}
