-- Rich metadata from the structured four-role question bank.
CREATE TABLE IF NOT EXISTS content_question_metadata (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 question_id BIGINT NOT NULL,
 external_id VARCHAR(80) NOT NULL,
 question_type VARCHAR(80) NOT NULL,
 answer_guide TEXT NOT NULL,
 scoring_points TEXT NOT NULL,
 follow_up_templates TEXT NOT NULL,
 resume_variables VARCHAR(1000) NOT NULL DEFAULT '',
 topic_tags VARCHAR(1000) NOT NULL DEFAULT '',
 source_refs TEXT NOT NULL,
 content_nature VARCHAR(120) NOT NULL DEFAULT '',
 answer_nature VARCHAR(300) NOT NULL DEFAULT '',
 evaluation_nature VARCHAR(300) NOT NULL DEFAULT '',
 enabled BOOLEAN NOT NULL DEFAULT TRUE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT uq_question_metadata_question UNIQUE(question_id),
 CONSTRAINT uq_question_metadata_external UNIQUE(external_id),
 CONSTRAINT fk_question_metadata_question FOREIGN KEY(question_id) REFERENCES content_question(id)
);
CREATE INDEX ix_question_metadata_type ON content_question_metadata(question_type, enabled, external_id);
