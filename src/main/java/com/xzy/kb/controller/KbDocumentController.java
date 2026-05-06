package com.xzy.kb.controller;

import com.xzy.kb.common.ResultVO;
import com.xzy.kb.service.KbDocumentService;
import com.xzy.kb.vo.DocumentVO;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识库文档管理接口。
 */
@RestController
@RequestMapping("/api/kb/documents")
public class KbDocumentController {

    private final KbDocumentService documentService;

    public KbDocumentController(KbDocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * 上传文档。上传成功后会立即返回，后台异步解析和生成向量。
     */
    @PostMapping("/upload")
    public ResultVO<DocumentVO> upload(@RequestParam("file") MultipartFile file) {
        return ResultVO.success(documentService.upload(file));
    }

    /**
     * 查询文档列表和索引状态。
     */
    @GetMapping
    public ResultVO<List<DocumentVO>> listDocuments() {
        return ResultVO.success(documentService.listDocuments());
    }

    /**
     * 删除文档及其 chunk、embedding 和本地文件。
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResultVO.success();
    }
}
