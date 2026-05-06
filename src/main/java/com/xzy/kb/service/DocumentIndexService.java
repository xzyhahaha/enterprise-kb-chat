package com.xzy.kb.service;

public interface DocumentIndexService {

    /**
     * 异步解析文档并建立向量索引。
     */
    void indexDocument(Long documentId);
}
