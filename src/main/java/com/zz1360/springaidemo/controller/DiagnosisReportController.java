package com.zz1360.springaidemo.controller;

import java.nio.file.Path;

import com.zz1360.springaidemo.dto.AgentReportRequest;
import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import com.zz1360.springaidemo.service.DiagnosisReportService;
import com.zz1360.springaidemo.service.ReportAgentService;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class DiagnosisReportController {

    private final DiagnosisReportService diagnosisReportService;
    private final ReportAgentService reportAgentService;

    public DiagnosisReportController(
            DiagnosisReportService diagnosisReportService,
            ReportAgentService reportAgentService
    ) {
        this.diagnosisReportService = diagnosisReportService;
        this.reportAgentService = reportAgentService;
    }

    @PostMapping("/diagnosis")
    public ResponseEntity<ReportGenerationResponse> generateDiagnosisReport(
            @Valid @RequestBody DiagnosisReportRequest request
    ) {
        return ResponseEntity.status(201).body(diagnosisReportService.generateReport(request));
    }

    @PostMapping("/agent/diagnosis")
    public ResponseEntity<ReportGenerationResponse> generateDiagnosisReportWithAgent(
            @Valid @RequestBody AgentReportRequest request
    ) {
        return ResponseEntity.status(201).body(reportAgentService.generateReport(request));
    }

    @GetMapping("/{reportId}/download")
    public ResponseEntity<Resource> downloadReport(@PathVariable String reportId) {
        Path path = diagnosisReportService.resolveReportPath(reportId);
        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(path.getFileName().toString())
                        .build()
                        .toString())
                .body(resource);
    }

    @GetMapping("/{reportId}/preview")
    public ResponseEntity<Resource> previewReport(@PathVariable String reportId) {
        Path path = diagnosisReportService.resolveReportPath(reportId);
        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(path.getFileName().toString())
                        .build()
                        .toString())
                .body(resource);
    }
}
