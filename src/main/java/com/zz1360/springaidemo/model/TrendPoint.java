package com.zz1360.springaidemo.model;

import java.time.LocalDate;

public record TrendPoint(
        LocalDate date,
        int healthScore
) {
}
