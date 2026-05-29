package com.zz1360.springaidemo.model;

import java.time.Instant;

public record ReportListItem(
        String requestId,
        String reportId,
        String title,
        String inputSummary,
        ReportStatus status,
        String statusLabel,
        String fileName,
        String previewUrl,
        String downloadUrl,
        Instant createdAt,
        Instant updatedAt,
        Instant lastModifiedAt,
        Long sizeBytes,
        String errorMessage
) {
}
