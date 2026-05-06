package com.xzy.kb.service;

import java.util.List;

public interface VectorSearchService {

    /**
     * 根据问题向量检索最相关的知识片段。
     * 当前实现是 MySQL JSON + Java 余弦相似度，后续可以替换为 Milvus 或 pgvector。
     */
    List<RetrievedChunk> search(List<Double> queryVector, int topK);
}
