package com.zz1360.springaidemo.model;

import java.math.BigDecimal;

public record MetricSummary(
        String metricName,
        MetricDirection metricDirection,
        BigDecimal actualAverage,
        BigDecimal baselineAverage,
        BigDecimal deltaPercent,
        int score,
        String unit
) {
}
