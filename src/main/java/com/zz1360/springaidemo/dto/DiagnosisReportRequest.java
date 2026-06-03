package com.zz1360.springaidemo.dto;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DiagnosisReportRequest(
        @NotBlank String diagnosisObjectType,
        @NotBlank String diagnosisObjectId,
        String diagnosisObjectName,
        @NotBlank String attributionObjectType,
        List<String> attributionObjectIds,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        String reportGranularity,
        String analysisFocus,
        String anomalySensitivity,
        String reportDetailLevel
) {

    public static final String REPORT_GRANULARITY = "report_granularity";
    public static final String ANALYSIS_FOCUS = "analysis_focus";
    public static final String ANOMALY_SENSITIVITY = "anomaly_sensitivity";
    public static final String REPORT_DETAIL_LEVEL = "report_detail_level";

    public DiagnosisReportRequest {
        reportGranularity = defaultIfBlank(reportGranularity, "DAILY");
        analysisFocus = defaultIfBlank(analysisFocus, "COMPREHENSIVE");
        anomalySensitivity = defaultIfBlank(anomalySensitivity, "STANDARD");
        reportDetailLevel = defaultIfBlank(reportDetailLevel, "STANDARD");
    }

    public DiagnosisReportRequest(
            String diagnosisObjectType,
            String diagnosisObjectId,
            String diagnosisObjectName,
            String attributionObjectType,
            List<String> attributionObjectIds,
            LocalDate startDate,
            LocalDate endDate
    ) {
        this(
                diagnosisObjectType,
                diagnosisObjectId,
                diagnosisObjectName,
                attributionObjectType,
                attributionObjectIds,
                startDate,
                endDate,
                null,
                null,
                null,
                null
        );
    }

    @AssertTrue(message = "startDate must be earlier than or equal to endDate")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }

    public Map<String, String> reportParameterSelections() {
        Map<String, String> selections = new LinkedHashMap<>();
        selections.put(REPORT_GRANULARITY, reportGranularity);
        selections.put(ANALYSIS_FOCUS, analysisFocus);
        selections.put(ANOMALY_SENSITIVITY, anomalySensitivity);
        selections.put(REPORT_DETAIL_LEVEL, reportDetailLevel);
        return selections;
    }

    public DiagnosisReportRequest withReportParameterSelections(Map<String, String> selections) {
        return new DiagnosisReportRequest(
                diagnosisObjectType,
                diagnosisObjectId,
                diagnosisObjectName,
                attributionObjectType,
                attributionObjectIds,
                startDate,
                endDate,
                selections.get(REPORT_GRANULARITY),
                selections.get(ANALYSIS_FOCUS),
                selections.get(ANOMALY_SENSITIVITY),
                selections.get(REPORT_DETAIL_LEVEL)
        );
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
