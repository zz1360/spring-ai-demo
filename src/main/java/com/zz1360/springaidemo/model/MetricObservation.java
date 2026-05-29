package com.zz1360.springaidemo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MetricObservation(
        String diagnosisObjectType,
        String diagnosisObjectId,
        String diagnosisObjectName,
        String attributionObjectType,
        String attributionObjectId,
        String attributionObjectName,
        LocalDate metricDate,
        String metricName,
        MetricDirection metricDirection,
        BigDecimal actualValue,
        BigDecimal baselineValue,
        String unit
) {
}
