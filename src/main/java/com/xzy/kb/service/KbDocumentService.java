package com.xzy.kb.service;

import com.xzy.kb.vo.DocumentVO;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface KbDocumentService {

    /**
     * 保存上传文件和文档记录，并触发后台索引任务。
     */
    DocumentVO upload(MultipartFile file);

    List<DocumentVO> listDocuments();

    void deleteDocument(Long id);
}
