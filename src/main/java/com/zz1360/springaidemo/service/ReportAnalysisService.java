package com.zz1360.springaidemo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.model.AttributionImpact;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.Finding;
import com.zz1360.springaidemo.model.MetricDirection;
import com.zz1360.springaidemo.model.MetricObservation;
import com.zz1360.springaidemo.model.MetricSummary;
import com.zz1360.springaidemo.model.TrendPoint;
import org.springframework.stereotype.Service;

@Service
public class ReportAnalysisService {

    public DiagnosisAnalysis analyze(DiagnosisReportRequest request, List<MetricObservation> observations) {
        List<MetricSummary> metricSummaries = buildMetricSummaries(observations);
        List<AttributionImpact> attributionImpacts = buildAttributionImpacts(observations);
        List<TrendPoint> trendPoints = buildTrendPoints(observations);
        List<Finding> findings = buildFindings(metricSummaries, attributionImpacts, observations);
        int healthScore = metricSummaries.stream()
                .mapToInt(MetricSummary::score)
                .average()
                .stream()
                .mapToInt(value -> (int) Math.round(value))
                .findFirst()
                .orElse(0);

        String displayName = resolveDisplayName(request, observations);
        return new DiagnosisAnalysis(
                request,
                displayName,
                request.startDate(),
                request.endDate(),
                healthScore,
                metricSummaries,
                attributionImpacts,
                trendPoints,
                findings,
                null,
                observations.size()
        );
    }

    private List<MetricSummary> buildMetricSummaries(List<MetricObservation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(MetricObservation::metricName, LinkedHashMap::new, Collectors.toList()))
                .entrySet()
                .stream()
                .map(entry -> {
                    List<MetricObservation> values = entry.getValue();
                    BigDecimal actualAverage = average(values, MetricObservation::actualValue);
                    BigDecimal baselineAverage = average(values, MetricObservation::baselineValue);
                    MetricDirection direction = values.getFirst().metricDirection();
                    BigDecimal deltaPercent = percentageDelta(actualAverage, baselineAverage);
                    int score = score(actualAverage, baselineAverage, direction);
                    return new MetricSummary(
                            entry.getKey(),
                            direction,
                            actualAverage,
                            baselineAverage,
                            deltaPercent,
                            score,
                            values.getFirst().unit()
                    );
                })
                .sorted(Comparator.comparingInt(MetricSummary::score))
                .toList();
    }

    private List<AttributionImpact> buildAttributionImpacts(List<MetricObservation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(MetricObservation::attributionObjectId, LinkedHashMap::new, Collectors.toList()))
                .entrySet()
                .stream()
                .map(entry -> {
                    List<MetricObservation> values = entry.getValue();
                    BigDecimal impactScore = averageImpact(values);
                    int healthScore = values.stream()
                            .collect(Collectors.groupingBy(MetricObservation::metricName))
                            .values()
                            .stream()
                            .mapToInt(metricValues -> score(
                                    average(metricValues, MetricObservation::actualValue),
                                    average(metricValues, MetricObservation::baselineValue),
                                    metricValues.getFirst().metricDirection()))
                            .average()
                            .stream()
                            .mapToInt(value -> (int) Math.round(value))
                            .findFirst()
                            .orElse(0);
                    List<String> keyMetrics = values.stream()
                            .collect(Collectors.groupingBy(MetricObservation::metricName))
                            .entrySet()
                            .stream()
                            .sorted(Comparator.comparing(entryValue -> averageImpact(entryValue.getValue()), Comparator.reverseOrder()))
                            .limit(3)
                            .map(Map.Entry::getKey)
                            .toList();
                    return new AttributionImpact(
                            entry.getKey(),
                            values.getFirst().attributionObjectName(),
                            impactScore,
                            healthScore,
                            keyMetrics
                    );
                })
                .sorted(Comparator.comparing(AttributionImpact::impactScore).reversed())
                .toList();
    }

    private List<TrendPoint> buildTrendPoints(List<MetricObservation> observations) {
        return observations.stream()
                .collect(Collectors.groupingBy(MetricObservation::metricDate, LinkedHashMap::new, Collectors.toList()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    int score = entry.getValue()
                            .stream()
                            .collect(Collectors.groupingBy(MetricObservation::metricName))
                            .values()
                            .stream()
                            .mapToInt(values -> score(
                                    average(values, MetricObservation::actualValue),
                                    average(values, MetricObservation::baselineValue),
                                    values.getFirst().metricDirection()))
                            .average()
                            .stream()
                            .mapToInt(value -> (int) Math.round(value))
                            .findFirst()
                            .orElse(0);
                    return new TrendPoint(entry.getKey(), score);
                })
                .toList();
    }

    private List<Finding> buildFindings(
            List<MetricSummary> metricSummaries,
            List<AttributionImpact> attributionImpacts,
            List<MetricObservation> observations
    ) {
        List<Finding> findings = new ArrayList<>();
        if (observations.isEmpty()) {
            findings.add(new Finding("未找到匹配数据", "当前诊断对象、归因对象和时间段没有命中模拟数据库。", "warning"));
            return findings;
        }

        metricSummaries.stream().min(Comparator.comparingInt(MetricSummary::score)).ifPresent(metric ->
                findings.add(new Finding(
                        "最需关注指标：" + metric.metricName(),
                        "当前均值 " + metric.actualAverage() + metric.unit()
                                + "，基线均值 " + metric.baselineAverage() + metric.unit()
                                + "，偏差 " + metric.deltaPercent() + "%。",
                        metric.score() < 85 ? "critical" : "warning"
                )));

        metricSummaries.stream().max(Comparator.comparingInt(MetricSummary::score)).ifPresent(metric ->
                findings.add(new Finding(
                        "表现较好指标：" + metric.metricName(),
                        "该指标健康分为 " + metric.score() + "，可作为后续优化的稳定基础。",
                        "positive"
                )));

        attributionImpacts.stream().findFirst().ifPresent(impact ->
                findings.add(new Finding(
                        "主要归因对象：" + impact.attributionObjectName(),
                        "综合负向影响约 " + impact.impactScore() + " 个百分点，重点相关指标为 "
                                + String.join("、", impact.keyMetrics()) + "。",
                        impact.impactScore().compareTo(BigDecimal.valueOf(10)) > 0 ? "critical" : "warning"
                )));

        return findings;
    }

    private String resolveDisplayName(DiagnosisReportRequest request, List<MetricObservation> observations) {
        if (request.diagnosisObjectName() != null && !request.diagnosisObjectName().isBlank()) {
            return request.diagnosisObjectName();
        }
        return observations.stream()
                .map(MetricObservation::diagnosisObjectName)
                .filter(name -> name != null && !name.isBlank())
                .findFirst()
                .orElse(request.diagnosisObjectId());
    }

    private BigDecimal average(List<MetricObservation> observations, Function<MetricObservation, BigDecimal> extractor) {
        if (observations.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = observations.stream()
                .map(extractor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(observations.size()), 2, RoundingMode.HALF_UP);
    }

    private int score(BigDecimal actual, BigDecimal baseline, MetricDirection direction) {
        if (baseline.compareTo(BigDecimal.ZERO) == 0) {
            return 100;
        }
        BigDecimal delta = percentageDelta(actual, baseline);
        BigDecimal raw = direction == MetricDirection.HIGHER_BETTER
                ? BigDecimal.valueOf(100).add(delta)
                : BigDecimal.valueOf(100).subtract(delta);
        return raw.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    private BigDecimal percentageDelta(BigDecimal actual, BigDecimal baseline) {
        if (baseline.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return actual.subtract(baseline)
                .multiply(BigDecimal.valueOf(100))
                .divide(baseline, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal averageImpact(List<MetricObservation> observations) {
        if (observations.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = observations.stream()
                .map(this::impactPercent)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(observations.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal impactPercent(MetricObservation observation) {
        BigDecimal baseline = observation.baselineValue();
        if (baseline.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal gap = observation.metricDirection() == MetricDirection.HIGHER_BETTER
                ? baseline.subtract(observation.actualValue())
                : observation.actualValue().subtract(baseline);
        return gap.max(BigDecimal.ZERO)
                .multiply(BigDecimal.valueOf(100))
                .divide(baseline, 2, RoundingMode.HALF_UP);
    }
}
