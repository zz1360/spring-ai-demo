package com.zz1360.springaidemo.model;

import java.nio.file.Path;
import java.time.Instant;

public record ReportArtifact(
        String reportId,
        String fileName,
        Path path,
        Instant generatedAt,
        String aiMode
) {
}
