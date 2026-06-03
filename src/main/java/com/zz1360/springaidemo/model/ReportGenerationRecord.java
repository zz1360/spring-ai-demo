package com.zz1360.springaidemo.model;

import java.time.Instant;
import java.util.List;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;

public record ReportGenerationRecord(
        String id,
        ReportStatus status,
        DiagnosisReportRequest request,
        String reportId,
        String fileName,
        String previewUrl,
        String downloadUrl,
        Instant createdAt,
        Instant updatedAt,
        String errorMessage
) {

    public String title() {
        String name = request.diagnosisObjectName();
        if (name == null || name.isBlank()) {
            name = request.diagnosisObjectId();
        }
        return "诊断报告 - " + name;
    }

    public String inputSummary() {
        String attributionIds = "全部" + request.attributionObjectType();
        List<String> ids = request.attributionObjectIds();
        if (ids != null && !ids.isEmpty()) {
            attributionIds = String.join(", ", ids);
        }
        return request.diagnosisObjectType() + "/" + request.diagnosisObjectId()
                + " · " + request.attributionObjectType() + ": " + attributionIds
                + " · " + request.startDate() + " 至 " + request.endDate()
                + " · " + request.reportGranularity()
                + " / " + request.analysisFocus();
    }
}
