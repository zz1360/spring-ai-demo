package com.zz1360.springaidemo.model;

import java.time.Instant;

public record GeneratedReportMetadata(
        String reportId,
        String title,
        String fileName,
        String previewUrl,
        String downloadUrl,
        Instant lastModifiedAt,
        long sizeBytes
) {
}
