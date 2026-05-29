package com.zz1360.springaidemo.model;

import java.time.LocalDate;
import java.util.List;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;

public record DiagnosisAnalysis(
        DiagnosisReportRequest request,
        String displayName,
        LocalDate startDate,
        LocalDate endDate,
        int healthScore,
        List<MetricSummary> metricSummaries,
        List<AttributionImpact> attributionImpacts,
        List<TrendPoint> trendPoints,
        List<Finding> findings,
        AiInsight insight,
        int observationCount
) {
}
