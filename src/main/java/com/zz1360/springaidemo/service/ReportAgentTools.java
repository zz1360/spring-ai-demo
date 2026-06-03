package com.zz1360.springaidemo.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import com.zz1360.springaidemo.model.AiInsight;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.MetricObservation;
import com.zz1360.springaidemo.model.ReportArtifact;
import com.zz1360.springaidemo.repository.MetricRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ReportAgentTools {

    private final MetricRepository metricRepository;
    private final ReportAnalysisService reportAnalysisService;
    private final AiInsightService aiInsightService;
    private final HtmlReportGenerator htmlReportGenerator;
    private final ObjectMapper objectMapper;

    public ReportAgentTools(
            MetricRepository metricRepository,
            ReportAnalysisService reportAnalysisService,
            AiInsightService aiInsightService,
            HtmlReportGenerator htmlReportGenerator,
            ObjectMapper objectMapper
    ) {
        this.metricRepository = metricRepository;
        this.reportAnalysisService = reportAnalysisService;
        this.aiInsightService = aiInsightService;
        this.htmlReportGenerator = htmlReportGenerator;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "列出当前系统可用的诊断对象。生成报告前先调用此工具确认 diagnosisObjectType 和 diagnosisObjectId。")
    public String listDiagnosisObjects() {
        return toJson(metricRepository.findDiagnosisObjectOptions());
    }

    @Tool(description = "列出当前系统可用的归因对象类型。生成报告前调用此工具确认 attributionObjectType。")
    public String listAttributionObjectTypes() {
        return toJson(metricRepository.findAttributionObjectTypes());
    }

    @Tool(description = "列出某个归因对象类型下可用的归因对象。用于确认 attributionObjectIds。")
    public String listAttributionObjects(
            @ToolParam(description = "归因对象类型，例如 person 或 aoi") String attributionObjectType
    ) {
        return toJson(metricRepository.findAttributionObjectOptions().stream()
                .filter(option -> option.objectType().equals(attributionObjectType))
                .toList());
    }

    @Tool(description = "按给定入参查询数据库、计算诊断分析并生成 HTML 报告。必须在确认对象和归因类型后调用。返回 ReportGenerationResponse JSON。")
    public String generateDiagnosisReport(
            @ToolParam(description = "诊断对象类型，例如 customer 或 venue") String diagnosisObjectType,
            @ToolParam(description = "诊断对象 ID，例如 C001、C002 或 V001") String diagnosisObjectId,
            @ToolParam(description = "诊断对象名称，例如 客户A、客户B 或 一号场地") String diagnosisObjectName,
            @ToolParam(description = "归因对象类型，例如 person 或 aoi") String attributionObjectType,
            @ToolParam(required = false, description = "归因对象 ID，多个用英文逗号分隔；为空表示全部对象") String attributionObjectIds,
            @ToolParam(description = "诊断开始日期，格式 yyyy-MM-dd") String startDate,
            @ToolParam(description = "诊断结束日期，格式 yyyy-MM-dd") String endDate,
            @ToolParam(required = false, description = "汇总粒度，默认 DAILY") String reportGranularity,
            @ToolParam(required = false, description = "分析重点，默认 COMPREHENSIVE") String analysisFocus,
            @ToolParam(required = false, description = "异常敏感度，默认 STANDARD") String anomalySensitivity,
            @ToolParam(required = false, description = "报告详略，默认 STANDARD") String reportDetailLevel
    ) {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                diagnosisObjectType,
                diagnosisObjectId,
                diagnosisObjectName,
                attributionObjectType,
                parseIds(attributionObjectIds),
                LocalDate.parse(startDate),
                LocalDate.parse(endDate),
                reportGranularity,
                analysisFocus,
                anomalySensitivity,
                reportDetailLevel
        );

        List<MetricObservation> observations = metricRepository.findMetrics(request);
        DiagnosisAnalysis analysis = reportAnalysisService.analyze(request, observations);
        AiInsight insight = aiInsightService.generateDeterministicInsight(analysis, "spring-ai-agent-tool");
        DiagnosisAnalysis enrichedAnalysis = new DiagnosisAnalysis(
                analysis.request(),
                analysis.displayName(),
                analysis.startDate(),
                analysis.endDate(),
                analysis.healthScore(),
                analysis.metricSummaries(),
                analysis.attributionImpacts(),
                analysis.trendPoints(),
                analysis.findings(),
                insight,
                analysis.observationCount()
        );
        ReportArtifact artifact = htmlReportGenerator.generate(enrichedAnalysis);
        String baseUrl = "/api/reports/" + artifact.reportId();
        return toJson(new ReportGenerationResponse(
                artifact.reportId(),
                artifact.fileName(),
                baseUrl + "/download",
                baseUrl + "/preview",
                artifact.generatedAt(),
                "spring-ai-agent"
        ));
    }

    private List<String> parseIds(String ids) {
        if (ids == null || ids.isBlank()) {
            return List.of();
        }
        return Arrays.stream(ids.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .toList();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize report agent tool result.", ex);
        }
    }
}
