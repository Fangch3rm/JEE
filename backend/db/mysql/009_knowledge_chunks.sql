-- Curated, topic-scoped RAG corpus. A small SQL corpus keeps the course deployment simple.
CREATE TABLE IF NOT EXISTS content_knowledge_chunk (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 job_id BIGINT NOT NULL,
 category_id BIGINT NOT NULL,
 title VARCHAR(160) NOT NULL,
 content TEXT NOT NULL,
 tags VARCHAR(500) NOT NULL DEFAULT '',
 source_note VARCHAR(500) NOT NULL DEFAULT '',
 sort_order INT NOT NULL DEFAULT 0,
 enabled BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT fk_knowledge_job FOREIGN KEY(job_id) REFERENCES content_job(id),
 CONSTRAINT fk_knowledge_category FOREIGN KEY(category_id) REFERENCES content_category(id)
);
CREATE INDEX ix_knowledge_topic ON content_knowledge_chunk(job_id, category_id, enabled, sort_order, id);
