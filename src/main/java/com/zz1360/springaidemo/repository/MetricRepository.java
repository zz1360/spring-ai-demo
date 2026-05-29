package com.zz1360.springaidemo.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.model.AttributionObjectOption;
import com.zz1360.springaidemo.model.DateRange;
import com.zz1360.springaidemo.model.DiagnosisObjectOption;
import com.zz1360.springaidemo.model.MetricDirection;
import com.zz1360.springaidemo.model.MetricObservation;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

@Repository
public class MetricRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MetricRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MetricObservation> findMetrics(DiagnosisReportRequest request) {
        StringBuilder sql = new StringBuilder("""
                select diagnosis_object_type,
                       diagnosis_object_id,
                       diagnosis_object_name,
                       attribution_object_type,
                       attribution_object_id,
                       attribution_object_name,
                       metric_date,
                       metric_name,
                       metric_direction,
                       actual_value,
                       baseline_value,
                       unit
                from diagnosis_metrics
                where diagnosis_object_type = :diagnosisObjectType
                  and diagnosis_object_id = :diagnosisObjectId
                  and attribution_object_type = :attributionObjectType
                  and metric_date between :startDate and :endDate
                """);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("diagnosisObjectType", request.diagnosisObjectType())
                .addValue("diagnosisObjectId", request.diagnosisObjectId())
                .addValue("attributionObjectType", request.attributionObjectType())
                .addValue("startDate", request.startDate(), Types.DATE)
                .addValue("endDate", request.endDate(), Types.DATE);

        if (!CollectionUtils.isEmpty(request.attributionObjectIds())) {
            sql.append(" and attribution_object_id in (:attributionObjectIds)");
            params.addValue("attributionObjectIds", request.attributionObjectIds());
        }

        sql.append(" order by metric_date, attribution_object_id, metric_name");
        return jdbcTemplate.query(sql.toString(), params, new MetricObservationRowMapper());
    }

    public List<DiagnosisObjectOption> findDiagnosisObjectOptions() {
        String sql = """
                select distinct diagnosis_object_type, diagnosis_object_id, diagnosis_object_name
                from diagnosis_metrics
                order by diagnosis_object_type, diagnosis_object_name, diagnosis_object_id
                """;
        return jdbcTemplate.query(sql, new MapSqlParameterSource(), (rs, rowNum) -> new DiagnosisObjectOption(
                rs.getString("diagnosis_object_type"),
                rs.getString("diagnosis_object_id"),
                rs.getString("diagnosis_object_name")
        ));
    }

    public List<String> findAttributionObjectTypes() {
        String sql = """
                select distinct attribution_object_type
                from diagnosis_metrics
                order by attribution_object_type
                """;
        return jdbcTemplate.queryForList(sql, new MapSqlParameterSource(), String.class);
    }

    public List<AttributionObjectOption> findAttributionObjectOptions() {
        String sql = """
                select distinct attribution_object_type, attribution_object_id, attribution_object_name
                from diagnosis_metrics
                order by attribution_object_type, attribution_object_name, attribution_object_id
                """;
        return jdbcTemplate.query(sql, new MapSqlParameterSource(), (rs, rowNum) -> new AttributionObjectOption(
                rs.getString("attribution_object_type"),
                rs.getString("attribution_object_id"),
                rs.getString("attribution_object_name")
        ));
    }

    public DateRange findAvailableDateRange() {
        String sql = "select min(metric_date) as start_date, max(metric_date) as end_date from diagnosis_metrics";
        return jdbcTemplate.queryForObject(sql, new MapSqlParameterSource(), (rs, rowNum) -> new DateRange(
                rs.getDate("start_date").toLocalDate(),
                rs.getDate("end_date").toLocalDate()
        ));
    }

    private static final class MetricObservationRowMapper implements RowMapper<MetricObservation> {

        @Override
        public MetricObservation mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new MetricObservation(
                    rs.getString("diagnosis_object_type"),
                    rs.getString("diagnosis_object_id"),
                    rs.getString("diagnosis_object_name"),
                    rs.getString("attribution_object_type"),
                    rs.getString("attribution_object_id"),
                    rs.getString("attribution_object_name"),
                    rs.getDate("metric_date").toLocalDate(),
                    rs.getString("metric_name"),
                    MetricDirection.valueOf(rs.getString("metric_direction")),
                    rs.getBigDecimal("actual_value"),
                    rs.getBigDecimal("baseline_value"),
                    rs.getString("unit")
            );
        }
    }
}
