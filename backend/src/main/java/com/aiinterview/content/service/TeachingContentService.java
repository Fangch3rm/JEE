package com.aiinterview.content.service;

import com.aiinterview.content.common.BusinessException;
import com.aiinterview.content.dto.DemoStatus;
import com.aiinterview.content.dto.Difficulty;
import com.aiinterview.content.dto.Requests.CategoryInput;
import com.aiinterview.content.dto.Requests.DemoInput;
import com.aiinterview.content.dto.Requests.JobInput;
import com.aiinterview.content.dto.Requests.KnowledgeChunkInput;
import com.aiinterview.content.dto.Requests.QuestionMetadataInput;
import com.aiinterview.content.dto.Requests.QuestionInput;
import com.aiinterview.content.dto.Requests.StageInput;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Validator;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TeachingContentService {
  private static final String PREFIX = "【测试】";
  private final ContentService content;
  private final ObjectMapper json;
  private final Validator validator;

  public TeachingContentService(ContentService content, ObjectMapper json, Validator validator) {
    this.content = content;
    this.json = json;
    this.validator = validator;
  }

  @Transactional
  public ImportResult install() {
    var bundle = load();
    int jobs = 0;
    int categories = 0;
    int questions = 0;
    int publishedDemos = 0;
    int skippedJobs = 0;
    for (var sample : bundle.jobs()) {
      var job = sample.job();
      var name = PREFIX + job.name();
      if (content.hasJob(name)) {
        skippedJobs++;
        continue;
      }
      long jobId;
      try {
        jobId = content.createJob(checked(new JobInput(name, job.description(), job.requirements(),
            job.interviewFocus(), job.enabled(), job.sortOrder() + 100))).getId();
      } catch (DuplicateKeyException conflict) {
        throw BusinessException.conflict("测试题库正在导入，请刷新后查看结果");
      }
      jobs++;
      int order = 1;
      for (var category : sample.categories()) {
        long categoryId = content.createCategory(checked(new CategoryInput(jobId, category.name(),
            category.description(), true, order++))).getId();
        categories++;
        for (var question : category.questions()) {
          content.createQuestion(checked(new QuestionInput(jobId, categoryId, question.title(),
              question.content(), question.difficulty(), question.referencePoints(), bundle.source(), true)));
          questions++;
        }
        var chunks = category.knowledge() == null ? List.<TeachingKnowledge>of() : category.knowledge();
        // Early course bundles predate the corpus field. Their explicit reference points are
        // still a safe, reviewable seed corpus rather than silently falling back to free-form AI.
        if (chunks.isEmpty()) {
          String points = category.questions().stream().map(TeachingQuestion::referencePoints)
              .reduce((left, right) -> left + "\n" + right).orElse("");
          chunks = List.of(new TeachingKnowledge(category.name() + "核心要点", points, category.name(),
              knowledgeSource(category.name(), bundle.source())));
        }
        int knowledgeOrder = 1;
        for (var chunk : chunks) {
          content.createKnowledgeChunk(checked(new KnowledgeChunkInput(jobId, categoryId, chunk.title(), chunk.content(),
              chunk.tags(), chunk.sourceNote(), knowledgeOrder++, true)));
        }
      }
      var demo = sample.demo();
      var created = content.createDemo(checked(new DemoInput(jobId, PREFIX + demo.title(), demo.introduction(),
          demo.sourceNote(), demo.stages())));
      content.setDemoStatus(created.id(), DemoStatus.PUBLISHED);
      publishedDemos++;
    }
    return new ImportResult(jobs, categories, questions, publishedDemos, skippedJobs);
  }

  /** Import the reviewed four-role JSON bundle and retain its rich scoring/follow-up metadata. */
  @Transactional
  public CoreImportResult installCoreBank() {
    JsonNode root = loadCore();
    Map<String, JsonNode> sources = new HashMap<>();
    root.path("资料目录").forEach(source -> sources.put(source.path("资料ID").asText(), source));
    int jobs = 0, categories = 0, questions = 0, knowledgeChunks = 0, metadata = 0, skippedJobs = 0;
    JsonNode allQuestions = root.path("核心题目");
    for (JsonNode role : root.path("岗位配置")) {
      String externalRoleId = required(role, "岗位ID");
      String roleName = required(role, "岗位");
      if (content.hasJob(roleName)) {
        skippedJobs++;
        continue;
      }
      List<String> topics = new ArrayList<>();
      for (JsonNode topic : role.path("专题知识点")) topics.add(required(topic, "专题"));
      String requirements = topics.isEmpty() ? "岗位核心技术与问题排查" : String.join("、", topics);
      long jobId = content.createJob(checked(new JobInput(roleName,
          "面向应届生与初级岗位的" + roleName + "核心面试题库。", requirements,
          "按基础技术、场景分析、问题排查、项目经历与沟通能力综合考察。", true, 20 + jobs))).getId();
      jobs++;
      Map<String, Long> categoryIds = new HashMap<>();
      int categoryOrder = 1;
      for (JsonNode topic : role.path("专题知识点")) {
        String name = required(topic, "专题");
        String points = textArray(topic.path("关键知识点"));
        long categoryId = content.createCategory(checked(new CategoryInput(jobId, name,
            points.isBlank() ? "岗位专题知识" : points, true, categoryOrder++))).getId();
        categoryIds.put(name, categoryId);
        String sourceNote = sourceNote(sources, List.of());
        content.createKnowledgeChunk(checked(new KnowledgeChunkInput(jobId, categoryId,
            name + "核心知识点", points.isBlank() ? name : points, name, sourceNote, categoryOrder, true)));
        knowledgeChunks++;
        categories++;
      }
      for (JsonNode question : allQuestions) {
        if (!externalRoleId.equals(question.path("岗位ID").asText())) continue;
        String externalId = required(question, "题目ID");
        String questionText = required(question, "题目");
        List<String> questionTopics = textList(question.path("专题/知识分类"));
        String primaryTopic = questionTopics.isEmpty() ? "综合能力" : questionTopics.getFirst();
        Long categoryIdValue = categoryIds.get(primaryTopic);
        if (categoryIdValue == null) {
          categoryIdValue = content.createCategory(checked(new CategoryInput(jobId, primaryTopic,
              "题目关联专题", true, categoryOrder++))).getId();
          categoryIds.put(primaryTopic, categoryIdValue);
          categories++;
        }
        long categoryId = categoryIdValue;
        String scoring = scoringPoints(question.path("评分点"));
        var createdQuestion = content.createQuestion(checked(new QuestionInput(jobId, categoryId,
            externalId + " · " + truncate(questionText, 170), questionText,
            difficulty(question.path("难度").asText()), scoring,
            sourceNote(sources, textList(question.path("资料来源"), "资料ID")), true)));
        questions++;
        content.createQuestionMetadata(checked(new QuestionMetadataInput(createdQuestion.getId(), externalId,
            required(question, "题目类型"), encode(question.path("参考答案或回答结构")),
            encode(question.path("评分点")), encode(question.path("可追问方向")),
            String.join(",", textList(question.path("简历变量"))), String.join(",", questionTopics),
            encode(question.path("资料来源")), question.path("内容标注").path("题干性质").asText(""),
            question.path("内容标注").path("回答结构性质").asText(""),
            question.path("内容标注").path("评分及追问性质").asText(""),
            question.path("是否启用").asBoolean(true))));
        metadata++;
      }
    }
    return new CoreImportResult(jobs, categories, questions, knowledgeChunks, metadata, skippedJobs);
  }

  private TeachingBundle load() {
    try (var stream = new ClassPathResource("teaching/content-samples.json").getInputStream()) {
      return json.readValue(stream, TeachingBundle.class);
    } catch (IOException failure) {
      throw new IllegalStateException("Teaching content bundle cannot be read", failure);
    }
  }

  private JsonNode loadCore() {
    try (var stream = new ClassPathResource("teaching/four-role-core-bank.json").getInputStream()) {
      return json.readTree(stream);
    } catch (IOException failure) {
      throw new IllegalStateException("Four-role question bank cannot be read", failure);
    }
  }

  private String required(JsonNode node, String field) {
    String value = node.path(field).asText("").trim();
    if (value.isBlank()) throw new IllegalStateException("Core question bank field is blank: " + field);
    return value;
  }

  private List<String> textList(JsonNode node) { return textList(node, null); }

  private List<String> textList(JsonNode node, String objectField) {
    List<String> values = new ArrayList<>();
    if (node != null && node.isArray()) for (JsonNode item : node) {
      String value = objectField == null ? item.asText("") : item.path(objectField).asText("");
      if (!value.isBlank()) values.add(value.trim());
    }
    return values;
  }

  private String textArray(JsonNode node) { return String.join("；", textList(node)); }

  private String scoringPoints(JsonNode node) {
    List<String> points = new ArrayList<>();
    if (node != null && node.isArray()) for (JsonNode dimension : node) {
      String name = dimension.path("维度").asText("");
      for (JsonNode item : dimension.path("判断项")) {
        String point = item.path("要点").asText("");
        if (!point.isBlank()) points.add((name.isBlank() ? "" : "[" + name + "] ") + point.trim());
      }
    }
    return points.isEmpty() ? "未提供结构化评分点" : String.join("\n", points);
  }

  private Difficulty difficulty(String value) {
    return switch (value) {
      case "简单", "基础", "容易" -> Difficulty.EASY;
      case "困难", "综合" -> Difficulty.HARD;
      default -> Difficulty.MEDIUM;
    };
  }

  private String sourceNote(Map<String, JsonNode> sources, List<String> ids) {
    if (ids.isEmpty()) return "四岗位核心题库；资料来源见题目元数据";
    List<String> values = new ArrayList<>();
    for (String id : ids) {
      JsonNode source = sources.get(id);
      values.add(source == null ? id : id + " " + source.path("资料名称").asText(id));
    }
    return truncate(String.join("；", values), 500);
  }

  private String encode(JsonNode value) {
    try { return json.writeValueAsString(value == null || value.isMissingNode() ? json.createArrayNode() : value); }
    catch (IOException error) { throw new IllegalStateException("题库元数据无法序列化", error); }
  }

  private String truncate(String value, int max) { return value.length() <= max ? value : value.substring(0, max); }

  private <T> T checked(T input) {
    if (!validator.validate(input).isEmpty()) throw new IllegalStateException("Invalid teaching content bundle");
    return input;
  }

  /** Source links document review provenance; the concise Chinese chunks are our own summaries. */
  private String knowledgeSource(String topic, String fallback) {
    return switch (topic) {
      case "Java 基础" -> "Oracle Java API: https://docs.oracle.com/en/java/javase/21/docs/api/";
      case "数据库与接口" -> "MySQL Reference Manual: https://dev.mysql.com/doc/refman/8.4/en/";
      case "Spring 与事务" -> "Spring Framework Reference: https://docs.spring.io/spring-framework/reference/";
      case "缓存与问题排查" -> "Redis Documentation: https://redis.io/docs/latest/";
      case "JavaScript 基础" -> "MDN Web Docs: https://developer.mozilla.org/zh-CN/docs/Web/JavaScript";
      case "Vue 与接口联调" -> "Vue Guide: https://cn.vuejs.org/guide/";
      case "浏览器与性能" -> "web.dev Performance: https://web.dev/learn/performance/";
      case "工程化与质量" -> "MDN Web Docs: https://developer.mozilla.org/zh-CN/";
      case "测试设计", "质量场景" -> "ISTQB Certified Tester Foundation Level: https://www.istqb.org/certifications/certified-tester-foundation-level";
      case "接口与数据验证" -> "Postman Learning Center: https://learning.postman.com/docs/";
      case "缺陷定位", "自动化与回归" -> "Selenium Documentation: https://www.selenium.dev/documentation/";
      case "TCP/IP 与连通性", "路由与冗余" -> "IETF RFC Editor: https://www.rfc-editor.org/";
      case "交换与 VLAN", "网络安全", "网络运维场景" -> "Cisco Networking: https://www.cisco.com/c/en/us/solutions/enterprise-networks.html";
      default -> fallback;
    };
  }

  public record ImportResult(int jobs, int categories, int questions, int publishedDemos, int skippedJobs) {}
  public record CoreImportResult(int jobs, int categories, int questions, int knowledgeChunks,
                                 int metadata, int skippedJobs) {}
  private record TeachingBundle(String source, List<TeachingJob> jobs) {}
  private record TeachingJob(JobInput job, List<TeachingCategory> categories, TeachingDemo demo) {}
  private record TeachingCategory(String name, String description, List<TeachingQuestion> questions,
                                  List<TeachingKnowledge> knowledge) {}
  private record TeachingQuestion(String title, String content, Difficulty difficulty, String referencePoints) {}
  private record TeachingKnowledge(String title, String content, String tags, String sourceNote) {}
  private record TeachingDemo(String title, String introduction, String sourceNote, List<StageInput> stages) {}
}
