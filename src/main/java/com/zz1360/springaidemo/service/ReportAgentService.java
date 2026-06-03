package com.zz1360.springaidemo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zz1360.springaidemo.dto.AgentReportRequest;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ReportAgentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReportAgentService.class);
    private static final Pattern DATE_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final ReportAgentTools reportAgentTools;
    private final ObjectMapper objectMapper;
    private final boolean aiEnabled;

    public ReportAgentService(
            ObjectProvider<ChatClient.Builder> chatClientBuilder,
            ReportAgentTools reportAgentTools,
            ObjectMapper objectMapper,
            @Value("${app.ai.enabled:false}") boolean aiEnabled
    ) {
        this.chatClientBuilder = chatClientBuilder;
        this.reportAgentTools = reportAgentTools;
        this.objectMapper = objectMapper;
        this.aiEnabled = aiEnabled;
    }

    public ReportGenerationResponse generateReport(AgentReportRequest request) {
        if (!aiEnabled) {
            return generateWithFallbackParser(request.message());
        }
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder == null) {
            return generateWithFallbackParser(request.message());
        }

        try {
            String content = builder.build()
                    .prompt()
                    .system("""
                            你是一个会使用工具的报表诊断 Agent。
                            你必须通过工具完成任务，不要臆造数据库中不存在的对象。
                            工作顺序：
                            1. 调用 listDiagnosisObjects 确认诊断对象。
                            2. 调用 listAttributionObjectTypes 和 listAttributionObjects 确认归因对象类型与对象。
                            3. 调用 generateDiagnosisReport 生成 HTML 报告。
                            4. 最终只返回 generateDiagnosisReport 工具返回的 JSON，不要额外解释，不要 Markdown。
                            如果用户没有给日期，默认使用 2026-05-01 到 2026-05-10。
                            """)
                    .user(request.message())
                    .tools(reportAgentTools)
                    .call()
                    .content();
            return parseResponse(content);
        } catch (Exception ex) {
            LOGGER.warn("Falling back to deterministic report agent parser because Spring AI agent failed.", ex);
            return generateWithFallbackParser(request.message());
        }
    }

    private ReportGenerationResponse generateWithFallbackParser(String instruction) {
        ParsedInstruction parsed = ParsedInstruction.from(instruction);
        String toolResult = reportAgentTools.generateDiagnosisReport(
                parsed.diagnosisObjectType(),
                parsed.diagnosisObjectId(),
                parsed.diagnosisObjectName(),
                parsed.attributionObjectType(),
                parsed.attributionObjectIds(),
                parsed.startDate().toString(),
                parsed.endDate().toString(),
                null,
                null,
                null,
                null
        );
        return parseResponse(toolResult);
    }

    private ReportGenerationResponse parseResponse(String content) {
        try {
            return objectMapper.readValue(extractJson(content), ReportGenerationResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Agent response is not a ReportGenerationResponse JSON.", ex);
        }
    }

    private String extractJson(String content) {
        if (content == null) {
            return "";
        }
        String trimmed = content.trim();
        if (trimmed.startsWith("```")) {
            int firstBrace = trimmed.indexOf('{');
            int lastBrace = trimmed.lastIndexOf('}');
            if (firstBrace >= 0 && lastBrace > firstBrace) {
                return trimmed.substring(firstBrace, lastBrace + 1);
            }
        }
        return trimmed;
    }

    private record ParsedInstruction(
            String diagnosisObjectType,
            String diagnosisObjectId,
            String diagnosisObjectName,
            String attributionObjectType,
            String attributionObjectIds,
            LocalDate startDate,
            LocalDate endDate
    ) {

        static ParsedInstruction from(String instruction) {
            String text = instruction == null ? "" : instruction;
            boolean venue = containsAny(text, "一号场地", "V001", "场地", "venue");
            String diagnosisObjectType = venue ? "venue" : "customer";
            String diagnosisObjectId = venue ? "V001" : containsAny(text, "客户B", "C002") ? "C002" : "C001";
            String diagnosisObjectName = venue ? "一号场地" : "C002".equals(diagnosisObjectId) ? "客户B" : "客户A";
            String attributionObjectType = venue || containsAny(text, "AOI", "aoi", "区域")
                    ? "aoi"
                    : "person";
            String attributionObjectIds = resolveAttributionObjectIds(text, attributionObjectType);
            List<LocalDate> dates = DATE_PATTERN.matcher(text)
                    .results()
                    .map(match -> LocalDate.parse(match.group()))
                    .toList();
            LocalDate startDate = dates.isEmpty() ? LocalDate.parse("2026-05-01") : dates.getFirst();
            LocalDate endDate = dates.size() < 2 ? LocalDate.parse("2026-05-10") : dates.get(1);
            return new ParsedInstruction(
                    diagnosisObjectType,
                    diagnosisObjectId,
                    diagnosisObjectName,
                    attributionObjectType,
                    attributionObjectIds,
                    startDate,
                    endDate
            );
        }

        private static String resolveAttributionObjectIds(String text, String attributionObjectType) {
            if ("aoi".equals(attributionObjectType)) {
                return joinDetected(text, List.of(
                        new Alias("入口区域", "A001"),
                        new Alias("A001", "A001"),
                        new Alias("收银区域", "A002"),
                        new Alias("A002", "A002"),
                        new Alias("货架区域", "A003"),
                        new Alias("A003", "A003")
                ));
            }
            return joinDetected(text, List.of(
                    new Alias("张三", "P001"),
                    new Alias("P001", "P001"),
                    new Alias("李四", "P002"),
                    new Alias("P002", "P002"),
                    new Alias("王五", "P003"),
                    new Alias("P003", "P003")
            ));
        }

        private static String joinDetected(String text, List<Alias> aliases) {
            return aliases.stream()
                    .filter(alias -> text.contains(alias.text()))
                    .map(Alias::id)
                    .distinct()
                    .reduce("", (left, right) -> left.isBlank() ? right : left + "," + right);
        }

        private static boolean containsAny(String text, String... needles) {
            for (String needle : needles) {
                if (text.contains(needle)) {
                    return true;
                }
            }
            return false;
        }

        private record Alias(String text, String id) {
        }
    }
}
