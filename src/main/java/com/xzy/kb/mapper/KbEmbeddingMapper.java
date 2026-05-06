package com.xzy.kb.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xzy.kb.entity.KbEmbedding;
import com.xzy.kb.vo.EmbeddingChunkRow;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface KbEmbeddingMapper extends BaseMapper<KbEmbedding> {

    /**
     * 查询已经完成索引的片段及其向量。
     * 第一版直接从 MySQL JSON 字段读取向量，后续替换向量库时可以删除这个查询。
     */
    @Select("""
            SELECT
                e.id AS embeddingId,
                e.chunk_id AS chunkId,
                e.model AS model,
                e.dimension AS dimension,
                e.vector_json AS vectorJson,
                c.document_id AS documentId,
                c.chunk_index AS chunkIndex,
                c.content AS content,
                c.source AS source,
                d.original_file_name AS documentName
            FROM kb_embedding e
            INNER JOIN kb_chunk c ON e.chunk_id = c.id
            INNER JOIN kb_document d ON c.document_id = d.id
            WHERE d.status = 'READY'
            """)
    List<EmbeddingChunkRow> selectReadyEmbeddingRows();
}
