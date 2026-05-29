package com.zz1360.springaidemo.service;

import java.nio.file.Path;
import java.util.List;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import com.zz1360.springaidemo.model.AiInsight;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.GeneratedReportMetadata;
import com.zz1360.springaidemo.model.MetricObservation;
import com.zz1360.springaidemo.model.ReportArtifact;
import com.zz1360.springaidemo.repository.MetricRepository;
import org.springframework.stereotype.Service;

@Service
public class DiagnosisReportService {

    private final MetricRepository metricRepository;
    private final ReportAnalysisService reportAnalysisService;
    private final AiInsightService aiInsightService;
    private final HtmlReportGenerator htmlReportGenerator;

    public DiagnosisReportService(
            MetricRepository metricRepository,
            ReportAnalysisService reportAnalysisService,
            AiInsightService aiInsightService,
            HtmlReportGenerator htmlReportGenerator
    ) {
        this.metricRepository = metricRepository;
        this.reportAnalysisService = reportAnalysisService;
        this.aiInsightService = aiInsightService;
        this.htmlReportGenerator = htmlReportGenerator;
    }

    public ReportGenerationResponse generateReport(DiagnosisReportRequest request) {
        List<MetricObservation> observations = metricRepository.findMetrics(request);
        DiagnosisAnalysis analysis = reportAnalysisService.analyze(request, observations);
        AiInsight insight = aiInsightService.generateInsight(analysis);
        DiagnosisAnalysis enrichedAnalysis = withInsight(analysis, insight);
        ReportArtifact artifact = htmlReportGenerator.generate(enrichedAnalysis);

        String baseUrl = "/api/reports/" + artifact.reportId();
        return new ReportGenerationResponse(
                artifact.reportId(),
                artifact.fileName(),
                baseUrl + "/download",
                baseUrl + "/preview",
                artifact.generatedAt(),
                artifact.aiMode()
        );
    }

    public Path resolveReportPath(String reportId) {
        return htmlReportGenerator.resolveExistingReport(reportId);
    }

    public List<GeneratedReportMetadata> listReports() {
        return htmlReportGenerator.listReports();
    }

    private DiagnosisAnalysis withInsight(DiagnosisAnalysis analysis, AiInsight insight) {
        return new DiagnosisAnalysis(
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
    }
}
