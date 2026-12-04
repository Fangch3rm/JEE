package com.aiinterview.formal.service;

import com.aiinterview.formal.domain.InterviewProblem;
import com.aiinterview.formal.domain.InterviewRecords;
import com.aiinterview.formal.domain.InterviewSession;
import com.aiinterview.formal.persistence.SqlInterviewStore;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.aiinterview.formal.domain.InterviewRecords.AnswerStatus.NO_ANSWER;
import static com.aiinterview.formal.domain.InterviewRecords.AnswerStatus.TRANSCRIBED;
import static com.aiinterview.formal.domain.InterviewSession.State.*;

public final class InterviewService implements InterviewRecords {
    private final SqlInterviewStore store;
    private final InterviewCatalog catalog;
    private final SpeechTranscriber speech;
    private final ProjectDeepDive projects;
    private final SpeechRhythmAnalyzer rhythm;
    private final Clock clock;

    public InterviewService(SqlInterviewStore store, InterviewCatalog catalog, SpeechTranscriber speech,
                     ProjectDeepDive projects, SpeechRhythmAnalyzer rhythm, Clock clock) {
        this.store = store;
        this.catalog = catalog;
        this.speech = speech;
        this.projects = projects;
        this.rhythm = rhythm;
        this.clock = clock;
    }

    public Options options(String studentId) {
        return new Options(catalog.roles(studentId), catalog.confirmedProjects(studentId), catalog.confirmedResumes(studentId),
                speech.available(), projects.available());
    }

    public View create(String studentId, Long roleId, String projectId) {
        if (roleId == null || projectId == null || projectId.isBlank()) {
            throw InterviewProblem.badRequest("请选择岗位和已确认项目");
        }
        if (!speech.available()) {
            throw InterviewProblem.speechUnavailable();
        }
        if (!projects.available()) throw InterviewProblem.modelUnavailable();
        var role = catalog.role(studentId, roleId).orElseThrow(() -> InterviewProblem.notFound("岗位不存在"));
        var project = catalog.confirmedProject(studentId, projectId)
                .orElseThrow(() -> InterviewProblem.notFound("当前学生没有该已确认项目"));
        String projectQuestion = projects.firstQuestion(role, project);
        InterviewSession session = new InterviewSession();
        session.id = UUID.randomUUID();
        session.studentId = studentId;
        session.roleId = roleId;
        session.projectId = projectId;
        session.roleSnapshot = role;
        session.projectSnapshot = project;
        session.createdAt = clock.millis();
        var questions = new ArrayList<InterviewSession.Question>();
        questions.add(new InterviewSession.Question(Stage.INTRODUCTION, null, null, null, "请围绕目标岗位做一段简短的自我介绍。",
                List.of("岗位相关经历", "个人能力", "条理清晰")));
        questions.add(new InterviewSession.Question(Stage.PROJECT, null, null, null, projectQuestion,
                List.of("项目目标", "本人职责", "技术选择与结果")));
        for (var technical : selectTechnicalQuestions(roleId, session.id)) {
            questions.add(new InterviewSession.Question(Stage.TECHNICAL, technical.id(), technical.categoryId(), technical.topic(),
                    technical.text(), technical.referencePoints()));
        }
        session.questions = List.copyOf(questions);
        session.show(session.questions.get(0), false, session.createdAt);
        store.insert(session);
        return view(session);
    }

    public View get(String studentId, UUID id) {
        return store.change(studentId, id, tx -> {
            tx.session().applyDeadlines(clock.millis());
            return view(tx.session());
        });
    }

    public View start(String studentId, UUID id, UUID turnId) {
        return store.change(studentId, id, tx -> {
            var session = tx.session();
            session.applyDeadlines(clock.millis());
            if (!session.current().id.equals(turnId) || session.state == ENDED) {
                throw InterviewProblem.conflict("当前题目已变更，请刷新会话");
            }
            if (session.state == READY) {
                session.start(clock.millis());
            }
            return view(session);
        });
    }

    public View stop(String studentId, UUID id, UUID turnId, boolean finish) {
        return store.change(studentId, id, tx -> {
            var session = tx.session();
            long now = clock.millis();
            session.applyDeadlines(now);
            if (session.current().id.equals(turnId) && session.state != ENDED) {
                if (session.state == RECORDING) {
                    session.stop(now);
                }
                if (finish && session.state == AWAITING_AUDIO) {
                    session.endAfterUpload = EndReason.EARLY_EXIT;
                }
            }
            return view(session);
        });
    }

    public View submit(String studentId, UUID id, UUID turnId, Audio audio) {
        store.change(studentId, id, tx -> {
            var session = tx.session();
            long now = clock.millis();
            session.applyDeadlines(now);
            if (session.turns.stream().anyMatch(turn -> turn.id.equals(turnId) && turn.audioAvailable)) {
                return null;
            }
            if (!session.current().id.equals(turnId) || session.state != AWAITING_AUDIO) {
                throw InterviewProblem.conflict("录音未停止或已超过上传期限");
            }
            tx.saveAudio(turnId, audio);
            session.current().audioAvailable = true;
            session.state = AUDIO_SAVED;
            return null;
        });
        return retry(studentId, id, turnId);
    }

    public View retry(String studentId, UUID id, UUID turnId) {
        var session = store.find(studentId, id)
                .orElseThrow(() -> InterviewProblem.notFound("面试会话不存在"));
        if (isCurrent(session, turnId, AUDIO_SAVED)) {
            Audio audio = store.audio(studentId, id, turnId)
                    .orElseThrow(() -> InterviewProblem.notFound("当前设备上找不到原录音，请在上传录音的设备上重试"));
            String transcript;
            try {
                transcript = speech.transcribe(audio.bytes(), audio.mediaType()).strip();
                if (transcript.length() > 12_000) {
                    throw InterviewProblem.speechUnavailable();
                }
            } catch (RuntimeException e) {
                throw InterviewProblem.speechUnavailable();
            }
            session = store.change(studentId, id, tx -> {
                var current = tx.session();
                if (isCurrent(current, turnId, AUDIO_SAVED)) {
                    var turn = current.current();
                    turn.transcript = transcript;
                    turn.status = transcript.isEmpty() ? NO_ANSWER : TRANSCRIBED;
                    turn.rhythm = rhythm.analyze(audio.bytes(), audio.mediaType(), turn.shownAt, turn.startedAt, transcript);
                    if ((turn.question.stage() == Stage.PROJECT || turn.question.stage() == Stage.TECHNICAL) && !turn.followUp
                            && current.turns.stream().noneMatch(item -> item.followUp) && !turn.timedOut
                            && turn.status == TRANSCRIBED && current.endAfterUpload == null
                            && current.remainingMillis >= ProjectQuestions.MIN_FOLLOW_UP_MILLIS) {
                        current.state = NEEDS_FOLLOW_UP;
                    } else {
                        current.advance(clock.millis());
                    }
                }
                return current;
            });
        }
        if (isCurrent(session, turnId, NEEDS_FOLLOW_UP)) {
            var turn = session.current();
            Optional<ProjectDeepDive.GeneratedFollowUp> question = followUp(session, turn);
            return completeFollowUp(studentId, id, turnId, question);
        }
        return view(session);
    }

    public View completeFollowUp(String studentId, UUID id, UUID turnId, Optional<ProjectDeepDive.GeneratedFollowUp> question) {
        return store.change(studentId, id, tx -> {
            var session = tx.session();
            if (isCurrent(session, turnId, NEEDS_FOLLOW_UP)) {
                if (question.isPresent()) {
                    var origin = session.current().question;
                    session.show(new InterviewSession.Question(origin.stage(), origin.id(), origin.categoryId(), origin.topic(),
                            question.get().text(), question.get().referencePoints()), true, clock.millis());
                } else {
                    session.advance(clock.millis());
                }
            }
            return view(session);
        });
    }

    public View end(String studentId, UUID id, EndReason reason) {
        if (reason != EndReason.EARLY_EXIT && reason != EndReason.INTERRUPTED) {
            throw InterviewProblem.badRequest("结束原因须为 EARLY_EXIT 或 INTERRUPTED");
        }
        return store.change(studentId, id, tx -> {
            var session = tx.session();
            if (session.state != ENDED) {
                session.end(reason, clock.millis());
            }
            return view(session);
        });
    }

    @Override
    public Optional<CompletedInterview> findCompleted(String studentId, UUID sessionId) {
        return store.find(studentId, sessionId).filter(session -> session.state == ENDED)
                .map(session -> new CompletedInterview(session.id, session.studentId, "FORMAL", session.roleId,
                        session.projectId, session.endReason, session.createdAt, session.endedAt,
                        session.questions.size() + (int) session.turns.stream().filter(turn -> turn.followUp).count(),
                        session.turns.stream().map(turn -> new Answer(turn.id, turn.question.stage(), turn.followUp,
                                turn.question.id(), turn.question.categoryId(), turn.question.topic(), turn.question.text(), turn.question.referencePoints(),
                                turn.transcript, turn.usedMillis, turn.timedOut, turn.audioAvailable, turn.status, turn.rhythm))
                                .toList()));
    }

    @Override
    public Optional<Audio> findAudio(String studentId, UUID sessionId, UUID turnId) {
        return store.audio(studentId, sessionId, turnId);
    }

    private boolean isCurrent(InterviewSession session, UUID turnId, InterviewSession.State state) {
        return session.state == state && session.current().id.equals(turnId);
    }

    private String introductionQuestion(InterviewCatalog.Role role, InterviewCatalog.ConfirmedResume resume) {
        if (!resume.internships().isEmpty()) {
            var experience = resume.internships().getFirst();
            String organization = blank(experience.organization()) ? "实习经历" : experience.organization();
            String title = blank(experience.title()) ? "相关工作" : experience.title();
            return "你的简历中写到曾在" + organization + "担任" + title + "。请结合这段经历和" + role.name() + "岗位，简要介绍你负责过的工作与收获。";
        }
        if (!resume.skills().isEmpty()) {
            String skills = String.join("、", resume.skills().stream().filter(value -> !blank(value)).limit(3).toList());
            if (!skills.isBlank()) return "请结合简历中列出的" + skills + "等技能，做一段与" + role.name() + "岗位相关的自我介绍。";
        }
        if (!resume.education().isEmpty()) {
            var education = resume.education().getFirst();
            String school = blank(education.organization()) ? "你的教育经历" : education.organization();
            return "请结合" + school + "的学习经历和简历中的项目，做一段与" + role.name() + "岗位相关的自我介绍。";
        }
        return "请围绕目标岗位做一段简短的自我介绍。";
    }

    private boolean blank(String value) { return value == null || value.isBlank(); }

    private Optional<ProjectDeepDive.GeneratedFollowUp> followUp(InterviewSession session, InterviewSession.Turn turn) {
        if (turn.question.stage() == Stage.PROJECT) {
            return projects.followUp(session.roleSnapshot, session.projectSnapshot,
                    List.of(new ProjectDeepDive.Exchange(turn.question.text(), turn.transcript)),
                    catalog.projectFollowUpTemplates(session.roleId), 0, session.remainingMillis);
        }
        if (turn.question.stage() == Stage.TECHNICAL) {
            var question = new InterviewCatalog.TechnicalQuestion(turn.question.id(), turn.question.categoryId(), turn.question.topic(),
                    turn.question.text(), turn.question.referencePoints(), "技术题");
            return projects.technicalFollowUp(session.roleSnapshot, question,
                    catalog.knowledge(session.roleId, turn.question.categoryId()),
                    catalog.questionFollowUps(turn.question.id()), turn.transcript, 0, session.remainingMillis);
        }
        return Optional.empty();
    }

    /**
     * Keep the formal interview broad, while retaining a graceful fallback for legacy or
     * administrator-created question banks that have fewer than three usable questions.
     */
    private List<InterviewCatalog.TechnicalQuestion> selectTechnicalQuestions(Long roleId, UUID sessionId) {
        var available = new ArrayList<>(catalog.technicalQuestions(roleId));
        var scoredTechnical = available.stream().filter(question -> !Set.of("项目经历追问题", "行为或沟通题")
                .contains(question.questionType())).toList();
        if (!scoredTechnical.isEmpty()) available = new ArrayList<>(scoredTechnical);
        if (available.isEmpty()) throw InterviewProblem.conflict("该岗位暂无可用技术题");
        if (available.size() < 3) return List.of(available.getFirst());

        Collections.shuffle(available, new java.util.Random(sessionId.getMostSignificantBits() ^ sessionId.getLeastSignificantBits()));
        var byTopic = new LinkedHashMap<Long, InterviewCatalog.TechnicalQuestion>();
        for (var question : available) byTopic.putIfAbsent(question.categoryId(), question);
        var selected = new ArrayList<>(byTopic.values());
        for (var question : available) {
            if (selected.size() >= 3) break;
            if (!selected.contains(question)) selected.add(question);
        }
        return selected.subList(0, Math.min(3, selected.size()));
    }

    private View view(InterviewSession session) {
        var turn = session.current();
        long now = clock.millis();
        long left = session.remainingMillis;
        if (session.state == RECORDING) {
            left -= Math.max(0, Math.min(now, turn.deadlineAt) - turn.startedAt);
        }
        return new View(session.id, session.state, session.roleId, session.resumeId, session.projectId, session.questionIndex + 1,
                session.questions.size(), left, now, session.endReason,
                session.state == ENDED ? null : new Prompt(turn.id, turn.question.stage(),
                        turn.question.text(), turn.followUp, turn.deadlineAt, turn.uploadBy));
    }

    public record Options(List<InterviewCatalog.Role> roles, List<InterviewCatalog.ProjectOption> projects,
                          List<InterviewCatalog.ResumeOption> resumes, boolean asrReady, boolean modelReady) {}

    public record Prompt(UUID id, Stage stage, String text, boolean followUp, long deadlineAt, long uploadBy) {}

    /** The candidate endpoint intentionally excludes scoring-only workflow details. */
    public CandidateView candidateView(View session) {
        CandidatePrompt prompt = session.turn() == null ? null : new CandidatePrompt(session.turn().id(), session.turn().text(),
                session.turn().stage(), session.turn().followUp(), session.turn().deadlineAt(), session.turn().uploadBy());
        return new CandidateView(session.id(), candidateState(session.state()), session.roleId(), session.projectId(), session.total(),
                session.remainingMillis(), session.serverTime(), session.endReason(), prompt);
    }

    private String candidateState(InterviewSession.State state) {
        return switch (state) {
            case AUDIO_SAVED, NEEDS_FOLLOW_UP -> "PROCESSING";
            default -> state.name();
        };
    }

    public record CandidatePrompt(UUID id, String text, Stage stage, boolean followUp, long deadlineAt, long uploadBy) {}

    public record CandidateView(UUID id, String state, Long roleId, String projectId, int total,
                                long remainingMillis, long serverTime, EndReason endReason, CandidatePrompt turn) {}

    public record View(UUID id, InterviewSession.State state, Long roleId, String resumeId, String projectId, int index, int total,
                long remainingMillis, long serverTime, EndReason endReason, Prompt turn) {}
}
