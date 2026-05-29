package com.zz1360.springaidemo.model;

import java.util.List;

public record AiInsight(
        String mode,
        String summary,
        List<String> recommendations
) {
}
