package com.zz1360.springaidemo.repository;

import java.util.List;
import java.util.Optional;

import com.zz1360.springaidemo.model.ReportParameterOption;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReportParameterRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public ReportParameterRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ReportParameterOption> findEnabledOptions(String parameterCode) {
        String sql = """
                select parameter_code,
                       parameter_name,
                       option_value,
                       option_label,
                       option_description,
                       sort_order,
                       default_option
                from report_parameter_options
                where parameter_code = :parameterCode
                  and enabled = true
                order by sort_order, id
                """;
        return jdbcTemplate.query(
                sql,
                new MapSqlParameterSource("parameterCode", parameterCode),
                (rs, rowNum) -> new ReportParameterOption(
                        rs.getString("parameter_code"),
                        rs.getString("parameter_name"),
                        rs.getString("option_value"),
                        rs.getString("option_label"),
                        rs.getString("option_description"),
                        rs.getInt("sort_order"),
                        rs.getBoolean("default_option")
                )
        );
    }

    public Optional<String> findDefaultValue(String parameterCode) {
        return findEnabledOptions(parameterCode).stream()
                .filter(ReportParameterOption::defaultOption)
                .map(ReportParameterOption::optionValue)
                .findFirst();
    }

    public boolean isEnabledOption(String parameterCode, String optionValue) {
        String sql = """
                select count(*)
                from report_parameter_options
                where parameter_code = :parameterCode
                  and option_value = :optionValue
                  and enabled = true
                """;
        Integer count = jdbcTemplate.queryForObject(
                sql,
                new MapSqlParameterSource()
                        .addValue("parameterCode", parameterCode)
                        .addValue("optionValue", optionValue),
                Integer.class
        );
        return count != null && count > 0;
    }
}
