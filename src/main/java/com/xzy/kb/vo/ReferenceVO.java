package com.xzy.kb.vo;

import com.xzy.kb.service.RetrievedChunk;
import com.xzy.kb.util.TextUtils;

/**
 * 回答引用来源，前端可用于展示答案依据。
 */
public class ReferenceVO {

    private Long documentId;
    private String documentName;
    private Long chunkId;
    private Integer chunkIndex;
    private String content;
    private String source;
    private Double score;

    public static ReferenceVO from(RetrievedChunk chunk) {
        ReferenceVO vo = new ReferenceVO();
        vo.setDocumentId(chunk.documentId());
        vo.setDocumentName(chunk.documentName());
        vo.setChunkId(chunk.chunkId());
        vo.setChunkIndex(chunk.chunkIndex());
        vo.setContent(TextUtils.abbreviate(chunk.content(), 500));
        vo.setSource(chunk.source());
        vo.setScore(chunk.score());
        return vo;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public Long getChunkId() {
        return chunkId;
    }

    public void setChunkId(Long chunkId) {
        this.chunkId = chunkId;
    }

    public Integer getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(Integer chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}
