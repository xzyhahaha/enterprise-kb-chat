package com.xzy.kb.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 知识库业务配置，对应 application.yml 中的 kb 前缀。
 */
@ConfigurationProperties(prefix = "kb")
public class KbProperties {

    private String storagePath = "./data/uploads";
    private int chunkTokenSize = 800;
    private int chunkOverlapTokens = 150;
    private int embeddingBatchSize = 16;
    private int retrieveTopK = 5;

    public String getStoragePath() {
        return storagePath;
    }

    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public int getChunkTokenSize() {
        return chunkTokenSize;
    }

    public void setChunkTokenSize(int chunkTokenSize) {
        this.chunkTokenSize = chunkTokenSize;
    }

    public int getChunkOverlapTokens() {
        return chunkOverlapTokens;
    }

    public void setChunkOverlapTokens(int chunkOverlapTokens) {
        this.chunkOverlapTokens = chunkOverlapTokens;
    }

    public int getEmbeddingBatchSize() {
        return embeddingBatchSize;
    }

    public void setEmbeddingBatchSize(int embeddingBatchSize) {
        this.embeddingBatchSize = embeddingBatchSize;
    }

    public int getRetrieveTopK() {
        return retrieveTopK;
    }

    public void setRetrieveTopK(int retrieveTopK) {
        this.retrieveTopK = retrieveTopK;
    }
}
