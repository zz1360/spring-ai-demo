package com.zz1360.springaidemo.dto;

import java.time.Instant;

public record ReportGenerationResponse(
        String reportId,
        String fileName,
        String downloadUrl,
        String previewUrl,
        Instant generatedAt,
        String aiMode
) {
}
