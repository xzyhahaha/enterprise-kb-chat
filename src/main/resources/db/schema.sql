CREATE DATABASE IF NOT EXISTS kb_chat
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE kb_chat;

CREATE TABLE IF NOT EXISTS kb_document (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  original_file_name VARCHAR(255) NOT NULL COMMENT '原始上传文件名',
  stored_file_name VARCHAR(255) NOT NULL COMMENT '磁盘保存文件名',
  file_path VARCHAR(1000) NOT NULL COMMENT '磁盘保存路径',
  file_type VARCHAR(20) NOT NULL COMMENT '文件类型：pdf/doc/docx/xls/xlsx',
  file_size BIGINT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '索引状态：PENDING/PARSING/READY/FAILED',
  chunk_count INT NOT NULL DEFAULT 0,
  error_message TEXT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  KEY idx_kb_document_status (status),
  KEY idx_kb_document_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS kb_chunk (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  document_id BIGINT NOT NULL,
  chunk_index INT NOT NULL,
  content LONGTEXT NOT NULL,
  token_count INT NOT NULL DEFAULT 0,
  source VARCHAR(512) NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_kb_chunk_doc_index (document_id, chunk_index),
  KEY idx_kb_chunk_document_id (document_id),
  CONSTRAINT fk_kb_chunk_document
    FOREIGN KEY (document_id) REFERENCES kb_document(id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS kb_embedding (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  chunk_id BIGINT NOT NULL,
  model VARCHAR(100) NOT NULL,
  dimension INT NOT NULL DEFAULT 0,
  vector_json JSON NOT NULL COMMENT 'Embedding 向量，第一版保存为 JSON 数组',
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_kb_embedding_chunk (chunk_id),
  KEY idx_kb_embedding_model (model),
  CONSTRAINT fk_kb_embedding_chunk
    FOREIGN KEY (chunk_id) REFERENCES kb_chunk(id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
