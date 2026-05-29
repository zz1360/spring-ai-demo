package com.zz1360.springaidemo.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.Locale;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.zz1360.springaidemo.config.ReportProperties;
import com.zz1360.springaidemo.exception.ReportGenerationException;
import com.zz1360.springaidemo.exception.ReportNotFoundException;
import com.zz1360.springaidemo.model.DiagnosisAnalysis;
import com.zz1360.springaidemo.model.GeneratedReportMetadata;
import com.zz1360.springaidemo.model.ReportArtifact;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class HtmlReportGenerator {

    private static final Pattern REPORT_ID_PATTERN = Pattern.compile("[0-9a-fA-F-]{36}");
    private static final Pattern REPORT_FILE_PATTERN = Pattern.compile("diagnosis-([0-9a-fA-F-]{36})\\.html");
    private static final Pattern TITLE_PATTERN = Pattern.compile("<title>(.*?)</title>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final TemplateEngine templateEngine;
    private final Path outputDir;

    public HtmlReportGenerator(TemplateEngine templateEngine, ReportProperties reportProperties) {
        this.templateEngine = templateEngine;
        this.outputDir = reportProperties.outputDir().toAbsolutePath().normalize();
    }

    public ReportArtifact generate(DiagnosisAnalysis analysis) {
        String reportId = UUID.randomUUID().toString();
        String fileName = "diagnosis-" + reportId + ".html";
        Instant generatedAt = Instant.now();
        Path path = resolveReportPath(reportId);

        Context context = new Context(Locale.CHINA);
        context.setVariable("analysis", analysis);
        context.setVariable("generatedAt", generatedAt);

        try {
            Files.createDirectories(outputDir);
            String html = templateEngine.process("report", context);
            Files.writeString(path, html, StandardCharsets.UTF_8);
            return new ReportArtifact(reportId, fileName, path, generatedAt, analysis.insight().mode());
        } catch (IOException ex) {
            throw new ReportGenerationException("Failed to write report file.", ex);
        }
    }

    public Path resolveExistingReport(String reportId) {
        Path path = resolveReportPath(reportId);
        if (!Files.exists(path)) {
            throw new ReportNotFoundException(reportId);
        }
        return path;
    }

    public List<GeneratedReportMetadata> listReports() {
        if (!Files.isDirectory(outputDir)) {
            return List.of();
        }

        try (Stream<Path> stream = Files.list(outputDir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .map(REPORT_FILE_PATTERN::matcher)
                    .filter(Matcher::matches)
                    .map(matcher -> readReportMetadata(matcher.group(1)))
                    .flatMap(Optional::stream)
                    .sorted(Comparator.comparing(GeneratedReportMetadata::lastModifiedAt).reversed())
                    .toList();
        } catch (IOException ex) {
            throw new ReportGenerationException("Failed to list report files.", ex);
        }
    }

    public Optional<GeneratedReportMetadata> readReportMetadata(String reportId) {
        Path path = resolveReportPath(reportId);
        if (!Files.isRegularFile(path)) {
            return Optional.empty();
        }
        try {
            String fileName = path.getFileName().toString();
            String baseUrl = "/api/reports/" + reportId;
            return Optional.of(new GeneratedReportMetadata(
                    reportId,
                    resolveReportTitle(path, fileName),
                    fileName,
                    baseUrl + "/preview",
                    baseUrl + "/download",
                    Files.getLastModifiedTime(path).toInstant(),
                    Files.size(path)
            ));
        } catch (IOException ex) {
            throw new ReportGenerationException("Failed to read report metadata.", ex);
        }
    }

    private String resolveReportTitle(Path path, String fallback) throws IOException {
        String html = Files.readString(path, StandardCharsets.UTF_8);
        Matcher matcher = TITLE_PATTERN.matcher(html);
        if (matcher.find()) {
            return HtmlUtils.htmlUnescape(matcher.group(1).trim());
        }
        return fallback;
    }

    private Path resolveReportPath(String reportId) {
        if (reportId == null || !REPORT_ID_PATTERN.matcher(reportId).matches()) {
            throw new ReportNotFoundException(String.valueOf(reportId));
        }
        Path resolved = outputDir.resolve("diagnosis-" + reportId + ".html").normalize();
        if (!resolved.startsWith(outputDir)) {
            throw new ReportNotFoundException(reportId);
        }
        return resolved;
    }
}
