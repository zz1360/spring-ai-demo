package com.zz1360.springaidemo.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import com.zz1360.springaidemo.model.ReportGenerationRecord;
import com.zz1360.springaidemo.model.ReportStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ReportRequestRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ReportRequestRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void insertPending(ReportGenerationRecord record) {
        String sql = """
                insert into report_generation_requests (
                    id, status,
                    diagnosis_object_type, diagnosis_object_id, diagnosis_object_name,
                    attribution_object_type, attribution_object_ids,
                    start_date, end_date,
                    created_at, updated_at
                )
                values (
                    :id, :status,
                    :diagnosisObjectType, :diagnosisObjectId, :diagnosisObjectName,
                    :attributionObjectType, :attributionObjectIds,
                    :startDate, :endDate,
                    :createdAt, :updatedAt
                )
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", record.id())
                .addValue("status", record.status().name())
                .addValue("diagnosisObjectType", record.request().diagnosisObjectType())
                .addValue("diagnosisObjectId", record.request().diagnosisObjectId())
                .addValue("diagnosisObjectName", record.request().diagnosisObjectName())
                .addValue("attributionObjectType", record.request().attributionObjectType())
                .addValue("attributionObjectIds", serializeIds(record.request().attributionObjectIds()))
                .addValue("startDate", record.request().startDate(), Types.DATE)
                .addValue("endDate", record.request().endDate(), Types.DATE)
                .addValue("createdAt", Timestamp.from(record.createdAt()))
                .addValue("updatedAt", Timestamp.from(record.updatedAt())));
        insertReportParameters(record.id(), record.request().reportParameterSelections());
    }

    public Optional<ReportGenerationRecord> findById(String id) {
        String sql = """
                select *
                from report_generation_requests
                where id = :id
                """;
        List<ReportGenerationRecord> records = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("id", id),
                new ReportGenerationRecordRowMapper()
        );
        return records.stream()
                .findFirst()
                .map(this::withReportParameters);
    }

    public List<ReportGenerationRecord> findByStatus(ReportStatus status) {
        StringBuilder sql = new StringBuilder("""
                select *
                from report_generation_requests
                """);
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (status != null) {
            sql.append(" where status = :status");
            params.addValue("status", status.name());
        }
        sql.append(" order by created_at desc");
        return jdbcTemplate.query(sql.toString(), params, new ReportGenerationRecordRowMapper()).stream()
                .map(this::withReportParameters)
                .toList();
    }

    public void markGenerated(String id, ReportGenerationResponse response) {
        String sql = """
                update report_generation_requests
                set status = :status,
                    report_id = :reportId,
                    file_name = :fileName,
                    preview_url = :previewUrl,
                    download_url = :downloadUrl,
                    updated_at = :updatedAt,
                    error_message = null
                where id = :id
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("status", ReportStatus.GENERATED.name())
                .addValue("reportId", response.reportId())
                .addValue("fileName", response.fileName())
                .addValue("previewUrl", response.previewUrl())
                .addValue("downloadUrl", response.downloadUrl())
                .addValue("updatedAt", Timestamp.from(response.generatedAt())));
    }

    public void markGenerationFailed(String id, String errorMessage) {
        String sql = """
                update report_generation_requests
                set updated_at = :updatedAt,
                    error_message = :errorMessage
                where id = :id
                """;
        jdbcTemplate.update(sql, new MapSqlParameterSource()
                .addValue("id", id)
                .addValue("updatedAt", Timestamp.from(Instant.now()))
                .addValue("errorMessage", truncate(errorMessage, 1000)));
    }

    private static String serializeIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return String.join(",", ids);
    }

    private static List<String> deserializeIds(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .toList();
    }

    private static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

    private void insertReportParameters(String requestId, Map<String, String> selections) {
        String sql = """
                insert into report_request_parameters (request_id, parameter_code, option_value)
                values (:requestId, :parameterCode, :optionValue)
                """;
        selections.forEach((parameterCode, optionValue) -> jdbcTemplate.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("requestId", requestId)
                        .addValue("parameterCode", parameterCode)
                        .addValue("optionValue", optionValue)
        ));
    }

    private ReportGenerationRecord withReportParameters(ReportGenerationRecord record) {
        String sql = """
                select parameter_code, option_value
                from report_request_parameters
                where request_id = :requestId
                order by parameter_code
                """;
        Map<String, String> selections = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("requestId", record.id()),
                rs -> {
                    Map<String, String> values = new LinkedHashMap<>();
                    while (rs.next()) {
                        values.put(rs.getString("parameter_code"), rs.getString("option_value"));
                    }
                    return values;
                }
        );
        if (selections == null || selections.isEmpty()) {
            return record;
        }
        return new ReportGenerationRecord(
                record.id(),
                record.status(),
                record.request().withReportParameterSelections(selections),
                record.reportId(),
                record.fileName(),
                record.previewUrl(),
                record.downloadUrl(),
                record.createdAt(),
                record.updatedAt(),
                record.errorMessage()
        );
    }

    private static final class ReportGenerationRecordRowMapper implements RowMapper<ReportGenerationRecord> {

        @Override
        public ReportGenerationRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            DiagnosisReportRequest request = new DiagnosisReportRequest(
                    rs.getString("diagnosis_object_type"),
                    rs.getString("diagnosis_object_id"),
                    rs.getString("diagnosis_object_name"),
                    rs.getString("attribution_object_type"),
                    deserializeIds(rs.getString("attribution_object_ids")),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getDate("end_date").toLocalDate()
            );

            return new ReportGenerationRecord(
                    rs.getString("id"),
                    ReportStatus.valueOf(rs.getString("status")),
                    request,
                    rs.getString("report_id"),
                    rs.getString("file_name"),
                    rs.getString("preview_url"),
                    rs.getString("download_url"),
                    rs.getTimestamp("created_at").toInstant(),
                    rs.getTimestamp("updated_at").toInstant(),
                    rs.getString("error_message")
            );
        }
    }
}
