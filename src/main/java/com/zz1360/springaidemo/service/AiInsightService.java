package com.zz1360.springaidemo.service;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zz1360.springaidemo.model.AiInsight;
import com.zz1360.springaidemo.model.AttributionImpact;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.MetricSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiInsightService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AiInsightService.class);

    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;
    private final ObjectMapper objectMapper;
    private final boolean aiEnabled;

    public AiInsightService(
            ObjectProvider<ChatClient.Builder> chatClientBuilder,
            ObjectMapper objectMapper,
            @Value("${app.ai.enabled:false}") boolean aiEnabled
    ) {
        this.chatClientBuilder = chatClientBuilder;
        this.objectMapper = objectMapper;
        this.aiEnabled = aiEnabled;
    }

    public AiInsight generateInsight(DiagnosisAnalysis analysis) {
        if (!aiEnabled) {
            return generateDeterministicInsight(analysis, "mock");
        }
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder == null) {
            return generateDeterministicInsight(analysis, "mock");
        }

        try {
            String content = builder.build()
                    .prompt()
                    .system("""
                            你是一个严谨的报表诊断分析智能体。你只能基于用户提供的数据生成结论。
                            请输出 JSON，字段为 summary:string 和 recommendations:string[]。
                            summary 用 80 字以内中文概括，recommendations 给 3 条可执行建议。
                            """)
                    .user(buildPrompt(analysis))
                    .call()
                    .content();
            AiPayload payload = objectMapper.readValue(content, AiPayload.class);
            return new AiInsight("spring-ai", payload.summary(), payload.recommendations());
        } catch (Exception ex) {
            LOGGER.warn("Falling back to deterministic insight because Spring AI call failed.", ex);
            return generateDeterministicInsight(analysis, "mock-fallback");
        }
    }

    private String buildPrompt(DiagnosisAnalysis analysis) {
        String metrics = analysis.metricSummaries()
                .stream()
                .map(metric -> metric.metricName()
                        + ": actualAvg=" + metric.actualAverage()
                        + ", baselineAvg=" + metric.baselineAverage()
                        + ", deltaPercent=" + metric.deltaPercent()
                        + ", score=" + metric.score())
                .reduce("", (left, right) -> left + "\n- " + right);
        String impacts = analysis.attributionImpacts()
                .stream()
                .limit(5)
                .map(impact -> impact.attributionObjectName()
                        + ": impactScore=" + impact.impactScore()
                        + ", healthScore=" + impact.healthScore()
                        + ", keyMetrics=" + impact.keyMetrics())
                .reduce("", (left, right) -> left + "\n- " + right);
        return """
                诊断对象：%s（%s）
                时间段：%s 至 %s
                综合健康分：%d
                样本数：%d
                指标摘要：%s
                归因对象影响：%s
                """.formatted(
                analysis.displayName(),
                analysis.request().diagnosisObjectType(),
                analysis.startDate(),
                analysis.endDate(),
                analysis.healthScore(),
                analysis.observationCount(),
                metrics,
                impacts
        );
    }

    public AiInsight generateDeterministicInsight(DiagnosisAnalysis analysis, String mode) {
        if (analysis.observationCount() == 0) {
            return new AiInsight(
                    mode,
                    "当前条件未匹配到可分析数据，建议先确认诊断对象、归因对象和时间范围。",
                    List.of("扩大诊断时间段后重试。", "检查诊断对象 ID 和归因对象类型是否正确。", "接入真实数据库后补充该对象的指标数据。")
            );
        }

        MetricSummary weakestMetric = analysis.metricSummaries().getFirst();
        AttributionImpact topImpact = analysis.attributionImpacts().isEmpty() ? null : analysis.attributionImpacts().getFirst();
        String summary = "综合健康分为 %d，主要短板集中在%s，优先处理%s相关影响。".formatted(
                analysis.healthScore(),
                weakestMetric.metricName(),
                topImpact == null ? "高偏差归因对象" : topImpact.attributionObjectName()
        );
        return new AiInsight(
                mode,
                summary,
                List.of(
                        "优先复盘“%s”的异常波动，确认是否存在流程、资源或质量问题。".formatted(weakestMetric.metricName()),
                        topImpact == null
                                ? "按归因对象补充更多明细数据，提升后续定位精度。"
                                : "针对“%s”建立专项跟踪，连续观察 3 到 5 个工作日的指标修复情况。".formatted(topImpact.attributionObjectName()),
                        "将健康分低于 90 的指标纳入每日看板，并设置基线偏离超过 10% 的预警。"
                )
        );
    }

    private record AiPayload(String summary, List<String> recommendations) {
    }
}
