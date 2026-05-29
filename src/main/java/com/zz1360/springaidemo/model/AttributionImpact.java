package com.zz1360.springaidemo.model;

import java.math.BigDecimal;
import java.util.List;

public record AttributionImpact(
        String attributionObjectId,
        String attributionObjectName,
        BigDecimal impactScore,
        int healthScore,
        List<String> keyMetrics
) {
}
