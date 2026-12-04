package com.aiinterview.content.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("content_question_metadata")
public class QuestionMetadata {
  @TableId(type = IdType.AUTO) private Long id;
  private Long questionId;
  private String externalId;
  private String questionType;
  private String answerGuide;
  private String scoringPoints;
  private String followUpTemplates;
  private String resumeVariables;
  private String topicTags;
  private String sourceRefs;
  private String contentNature;
  private String answerNature;
  private String evaluationNature;
  private Boolean enabled;
  private java.time.LocalDateTime createdAt;
  private java.time.LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long value) { id = value; }
  public Long getQuestionId() { return questionId; }
  public void setQuestionId(Long value) { questionId = value; }
  public String getExternalId() { return externalId; }
  public void setExternalId(String value) { externalId = value; }
  public String getQuestionType() { return questionType; }
  public void setQuestionType(String value) { questionType = value; }
  public String getAnswerGuide() { return answerGuide; }
  public void setAnswerGuide(String value) { answerGuide = value; }
  public String getScoringPoints() { return scoringPoints; }
  public void setScoringPoints(String value) { scoringPoints = value; }
  public String getFollowUpTemplates() { return followUpTemplates; }
  public void setFollowUpTemplates(String value) { followUpTemplates = value; }
  public String getResumeVariables() { return resumeVariables; }
  public void setResumeVariables(String value) { resumeVariables = value; }
  public String getTopicTags() { return topicTags; }
  public void setTopicTags(String value) { topicTags = value; }
  public String getSourceRefs() { return sourceRefs; }
  public void setSourceRefs(String value) { sourceRefs = value; }
  public String getContentNature() { return contentNature; }
  public void setContentNature(String value) { contentNature = value; }
  public String getAnswerNature() { return answerNature; }
  public void setAnswerNature(String value) { answerNature = value; }
  public String getEvaluationNature() { return evaluationNature; }
  public void setEvaluationNature(String value) { evaluationNature = value; }
  public Boolean getEnabled() { return enabled; }
  public void setEnabled(Boolean value) { enabled = value; }
  public java.time.LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(java.time.LocalDateTime value) { createdAt = value; }
  public java.time.LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(java.time.LocalDateTime value) { updatedAt = value; }
}
