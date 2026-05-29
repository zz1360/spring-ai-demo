package com.zz1360.springaidemo.service;

import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import com.zz1360.springaidemo.model.ReportGenerationRecord;
import com.zz1360.springaidemo.repository.ReportRequestRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ReportGenerationWorker {

    private final ReportRequestRepository reportRequestRepository;
    private final DiagnosisReportService diagnosisReportService;

    public ReportGenerationWorker(
            ReportRequestRepository reportRequestRepository,
            DiagnosisReportService diagnosisReportService
    ) {
        this.reportRequestRepository = reportRequestRepository;
        this.diagnosisReportService = diagnosisReportService;
    }

    @Async
    public void generate(String requestId) {
        reportRequestRepository.findById(requestId).ifPresent(this::generate);
    }

    private void generate(ReportGenerationRecord record) {
        try {
            ReportGenerationResponse response = diagnosisReportService.generateReport(record.request());
            reportRequestRepository.markGenerated(record.id(), response);
        } catch (RuntimeException ex) {
            reportRequestRepository.markGenerationFailed(record.id(), ex.getMessage());
        }
    }
}
