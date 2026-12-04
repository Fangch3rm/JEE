package com.aiinterview.formal.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectQuestionsTest {
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void groundsProjectFollowUpInCuratedTemplates() {
        var model = new CapturingModel();
        var questions = new ProjectQuestions(model, json);
        var project = new InterviewCatalog.ConfirmedProject("p1", "在线选课系统", "负责选课接口和重复提交校验",
                List.of("Java", "MySQL"), "实现选课功能并记录数据库结果");
        var template = new InterviewCatalog.FollowUpTemplate("JAVA-PF-4", "效果验证", "声称效果改善",
                "针对你提到的 {{change}}，优化前后如何验证？", "关注可比条件和验证证据");

        var result = questions.followUp(new InterviewCatalog.Role(1L, "Java 后端", List.of("Java")), project,
                List.of(new ProjectDeepDive.Exchange("请介绍项目", "我们优化了接口性能")), List.of(template), 0, 30_000);

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().text()).isEqualTo("请说明验证方式");
        assertThat(result.orElseThrow().referencePoints()).anyMatch(point -> point.contains("效果验证"));
        assertThat(model.input.path("followUpTemplates").get(0).path("id").asText()).isEqualTo("JAVA-PF-4");
        assertThat(model.system).contains("优先选择一个触发条件与最近回答匹配的模板");
    }

    private static final class CapturingModel implements ModelClient {
        private JsonNode input;
        private String system;

        @Override
        public JsonNode completeJson(String systemPrompt, JsonNode input) {
            this.system = systemPrompt;
            this.input = input;
            return new ObjectMapper().createObjectNode().put("question", "请说明验证方式").put("templateId", "JAVA-PF-4");
        }
    }
}
