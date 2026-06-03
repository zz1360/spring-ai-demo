package com.zz1360.springaidemo.model;

public record ReportParameterOption(
        String parameterCode,
        String parameterName,
        String optionValue,
        String optionLabel,
        String optionDescription,
        int sortOrder,
        boolean defaultOption
) {
}
