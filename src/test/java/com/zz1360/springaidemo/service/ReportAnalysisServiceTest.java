package com.zz1360.springaidemo.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.MetricDirection;
import com.zz1360.springaidemo.model.MetricObservation;
import org.junit.jupiter.api.Test;

class ReportAnalysisServiceTest {

    private final ReportAnalysisService service = new ReportAnalysisService();

    @Test
    void calculatesHealthScoreAndAttributionRanking() {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                "customer",
                "C001",
                "客户A",
                "person",
                null,
                LocalDate.parse("2026-05-01"),
                LocalDate.parse("2026-05-02")
        );
        List<MetricObservation> observations = List.of(
                observation("P001", "张三", "转化率", MetricDirection.HIGHER_BETTER, "80", "100", "%"),
                observation("P001", "张三", "异常率", MetricDirection.LOWER_BETTER, "110", "100", "%"),
                observation("P002", "李四", "转化率", MetricDirection.HIGHER_BETTER, "95", "100", "%"),
                observation("P002", "李四", "异常率", MetricDirection.LOWER_BETTER, "102", "100", "%")
        );

        DiagnosisAnalysis analysis = service.analyze(request, observations);

        assertThat(analysis.healthScore()).isEqualTo(91);
        assertThat(analysis.metricSummaries()).extracting("metricName").containsExactly("转化率", "异常率");
        assertThat(analysis.attributionImpacts().getFirst().attributionObjectId()).isEqualTo("P001");
        assertThat(analysis.findings()).isNotEmpty();
    }

    @Test
    void returnsNoDataFindingWhenObservationListIsEmpty() {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                "customer",
                "missing",
                null,
                "person",
                null,
                LocalDate.parse("2026-05-01"),
                LocalDate.parse("2026-05-02")
        );

        DiagnosisAnalysis analysis = service.analyze(request, List.of());

        assertThat(analysis.healthScore()).isZero();
        assertThat(analysis.findings()).singleElement()
                .satisfies(finding -> assertThat(finding.title()).isEqualTo("未找到匹配数据"));
    }

    private MetricObservation observation(
            String attributionObjectId,
            String attributionObjectName,
            String metricName,
            MetricDirection direction,
            String actual,
            String baseline,
            String unit
    ) {
        return new MetricObservation(
                "customer",
                "C001",
                "客户A",
                "person",
                attributionObjectId,
                attributionObjectName,
                LocalDate.parse("2026-05-01"),
                metricName,
                direction,
                new BigDecimal(actual),
                new BigDecimal(baseline),
                unit
        );
    }
}
