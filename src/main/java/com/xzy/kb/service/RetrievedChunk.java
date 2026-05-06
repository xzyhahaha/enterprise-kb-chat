package com.xzy.kb.service;

/**
 * 检索命中的知识库片段，携带相似度分数和引用来源信息。
 */
public record RetrievedChunk(
        Long documentId,
        String documentName,
        Long chunkId,
        Integer chunkIndex,
        String content,
        String source,
        double score) {
}
