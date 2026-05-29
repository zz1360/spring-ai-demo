package com.zz1360.springaidemo.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.model.GeneratedReportMetadata;
import com.zz1360.springaidemo.model.ReportGenerationRecord;
import com.zz1360.springaidemo.model.ReportListItem;
import com.zz1360.springaidemo.model.ReportStatus;
import com.zz1360.springaidemo.repository.ReportRequestRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportRequestService {

    private final ReportRequestRepository reportRequestRepository;
    private final HtmlReportGenerator htmlReportGenerator;
    private final ReportGenerationWorker reportGenerationWorker;

    public ReportRequestService(
            ReportRequestRepository reportRequestRepository,
            HtmlReportGenerator htmlReportGenerator,
            ReportGenerationWorker reportGenerationWorker
    ) {
        this.reportRequestRepository = reportRequestRepository;
        this.htmlReportGenerator = htmlReportGenerator;
        this.reportGenerationWorker = reportGenerationWorker;
    }

    public String submit(DiagnosisReportRequest request) {
        Instant now = Instant.now();
        String requestId = UUID.randomUUID().toString();
        ReportGenerationRecord record = new ReportGenerationRecord(
                requestId,
                ReportStatus.PENDING,
                request,
                null,
                null,
                null,
                null,
                now,
                now,
                null
        );
        reportRequestRepository.insertPending(record);
        reportGenerationWorker.generate(requestId);
        return requestId;
    }

    public List<ReportListItem> listReports(ReportStatus status) {
        List<ReportGenerationRecord> records = reportRequestRepository.findByStatus(status);
        List<ReportListItem> items = new ArrayList<>();
        Set<String> trackedReportIds = new HashSet<>();

        for (ReportGenerationRecord record : records) {
            if (record.reportId() != null) {
                trackedReportIds.add(record.reportId());
            }
            items.add(toListItem(record));
        }

        if (status == null || status == ReportStatus.GENERATED) {
            htmlReportGenerator.listReports().stream()
                    .filter(metadata -> !trackedReportIds.contains(metadata.reportId()))
                    .map(this::toListItem)
                    .forEach(items::add);
        }

        return items.stream()
                .sorted((left, right) -> right.updatedAt().compareTo(left.updatedAt()))
                .toList();
    }

    private ReportListItem toListItem(ReportGenerationRecord record) {
        Optional<GeneratedReportMetadata> metadata = Optional.ofNullable(record.reportId())
                .flatMap(htmlReportGenerator::readReportMetadata);

        return new ReportListItem(
                record.id(),
                record.reportId(),
                metadata.map(GeneratedReportMetadata::title).orElse(record.title()),
                record.inputSummary(),
                record.status(),
                record.status().displayName(),
                metadata.map(GeneratedReportMetadata::fileName).orElse(record.fileName()),
                metadata.map(GeneratedReportMetadata::previewUrl).orElse(record.previewUrl()),
                metadata.map(GeneratedReportMetadata::downloadUrl).orElse(record.downloadUrl()),
                record.createdAt(),
                record.updatedAt(),
                metadata.map(GeneratedReportMetadata::lastModifiedAt).orElse(record.updatedAt()),
                metadata.map(GeneratedReportMetadata::sizeBytes).orElse(null),
                record.errorMessage()
        );
    }

    private ReportListItem toListItem(GeneratedReportMetadata metadata) {
        return new ReportListItem(
                null,
                metadata.reportId(),
                metadata.title(),
                "由 reports 目录中的既有 HTML 文件发现",
                ReportStatus.GENERATED,
                ReportStatus.GENERATED.displayName(),
                metadata.fileName(),
                metadata.previewUrl(),
                metadata.downloadUrl(),
                metadata.lastModifiedAt(),
                metadata.lastModifiedAt(),
                metadata.lastModifiedAt(),
                metadata.sizeBytes(),
                null
        );
    }
}
