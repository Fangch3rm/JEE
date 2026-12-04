package com.aiinterview.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("content_knowledge_chunk")
public class KnowledgeChunk {
  @TableId(type = IdType.AUTO) private Long id;
  private Long jobId;
  private Long categoryId;
  private String title;
  private String content;
  private String tags;
  private String sourceNote;
  private Integer sortOrder;
  private Boolean enabled;
  private java.time.LocalDateTime createdAt;
  private java.time.LocalDateTime updatedAt;
  public Long getId() { return id; }
  public void setId(Long value) { id = value; }
  public Long getJobId() { return jobId; }
  public void setJobId(Long value) { jobId = value; }
  public Long getCategoryId() { return categoryId; }
  public void setCategoryId(Long value) { categoryId = value; }
  public String getTitle() { return title; }
  public void setTitle(String value) { title = value; }
  public String getContent() { return content; }
  public void setContent(String value) { content = value; }
  public String getTags() { return tags; }
  public void setTags(String value) { tags = value; }
  public String getSourceNote() { return sourceNote; }
  public void setSourceNote(String value) { sourceNote = value; }
  public Integer getSortOrder() { return sortOrder; }
  public void setSortOrder(Integer value) { sortOrder = value; }
  public Boolean getEnabled() { return enabled; }
  public void setEnabled(Boolean value) { enabled = value; }
  public java.time.LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(java.time.LocalDateTime value) { createdAt = value; }
  public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(java.time.LocalDateTime value) { updatedAt = value; }
}
