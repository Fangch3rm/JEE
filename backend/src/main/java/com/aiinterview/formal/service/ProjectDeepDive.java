package com.aiinterview.formal.service;

import java.util.List;
import java.util.Optional;

public interface ProjectDeepDive {
    boolean available();
    String firstQuestion(InterviewCatalog.Role role, InterviewCatalog.ConfirmedProject project);

    Optional<GeneratedFollowUp> followUp(InterviewCatalog.Role role, InterviewCatalog.ConfirmedProject project,
                              List<Exchange> history, List<InterviewCatalog.FollowUpTemplate> templates,
                              int followUpsUsed, long remainingMillis);

    Optional<GeneratedFollowUp> technicalFollowUp(InterviewCatalog.Role role, InterviewCatalog.TechnicalQuestion question,
                                       List<InterviewCatalog.KnowledgeSnippet> knowledge,
                                       List<InterviewCatalog.FollowUpTemplate> templates, String answer,
                                       int followUpsUsed, long remainingMillis);

    record Exchange(String question, String transcript) {}

    /** A generated follow-up carries the fixed evaluation basis selected for that question. */
    record GeneratedFollowUp(String text, List<String> referencePoints) {}
}
