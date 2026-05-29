package com.zz1360.springaidemo.config;

import java.nio.file.Path;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.reports")
public record ReportProperties(Path outputDir) {

    public ReportProperties {
        if (outputDir == null) {
            outputDir = Path.of("reports");
        }
    }
}
