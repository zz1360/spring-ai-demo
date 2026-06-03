package com.zz1360.springaidemo.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

public class ReportCreationForm {

    @NotBlank
    private String diagnosisObjectKey;

    @NotBlank
    private String attributionObjectType;

    private List<String> attributionObjectIds = new ArrayList<>();

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @NotBlank
    private String reportGranularity;

    @NotBlank
    private String analysisFocus;

    @NotBlank
    private String anomalySensitivity;

    @NotBlank
    private String reportDetailLevel;

    public DiagnosisReportRequest toRequest() {
        String[] parts = diagnosisObjectKey.split("\\|", 3);
        String objectType = parts.length > 0 ? parts[0] : "";
        String objectId = parts.length > 1 ? parts[1] : "";
        String objectName = parts.length > 2 ? parts[2] : objectId;
        return new DiagnosisReportRequest(
                objectType,
                objectId,
                objectName,
                attributionObjectType,
                normalizeAttributionObjectIds(),
                startDate,
                endDate,
                reportGranularity,
                analysisFocus,
                anomalySensitivity,
                reportDetailLevel
        );
    }

    private List<String> normalizeAttributionObjectIds() {
        if (attributionObjectIds == null) {
            return List.of();
        }
        return attributionObjectIds.stream()
                .filter(id -> id != null && !id.isBlank())
                .toList();
    }

    @AssertTrue(message = "请选择有效的诊断对象")
    public boolean isDiagnosisObjectKeyValid() {
        return diagnosisObjectKey != null && diagnosisObjectKey.split("\\|", 3).length == 3;
    }

    @AssertTrue(message = "开始日期必须早于或等于结束日期")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }

    public String getDiagnosisObjectKey() {
        return diagnosisObjectKey;
    }

    public void setDiagnosisObjectKey(String diagnosisObjectKey) {
        this.diagnosisObjectKey = diagnosisObjectKey;
    }

    public String getAttributionObjectType() {
        return attributionObjectType;
    }

    public void setAttributionObjectType(String attributionObjectType) {
        this.attributionObjectType = attributionObjectType;
    }

    public List<String> getAttributionObjectIds() {
        return attributionObjectIds;
    }

    public void setAttributionObjectIds(List<String> attributionObjectIds) {
        this.attributionObjectIds = attributionObjectIds;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReportGranularity() {
        return reportGranularity;
    }

    public void setReportGranularity(String reportGranularity) {
        this.reportGranularity = reportGranularity;
    }

    public String getAnalysisFocus() {
        return analysisFocus;
    }

    public void setAnalysisFocus(String analysisFocus) {
        this.analysisFocus = analysisFocus;
    }

    public String getAnomalySensitivity() {
        return anomalySensitivity;
    }

    public void setAnomalySensitivity(String anomalySensitivity) {
        this.anomalySensitivity = anomalySensitivity;
    }

    public String getReportDetailLevel() {
        return reportDetailLevel;
    }

    public void setReportDetailLevel(String reportDetailLevel) {
        this.reportDetailLevel = reportDetailLevel;
    }
}
