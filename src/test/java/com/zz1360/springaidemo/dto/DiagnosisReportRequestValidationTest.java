package com.zz1360.springaidemo.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class DiagnosisReportRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidRequest() {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                "customer",
                "C001",
                "客户A",
                "person",
                List.of("P001"),
                LocalDate.parse("2026-05-01"),
                LocalDate.parse("2026-05-10")
        );

        Set<ConstraintViolation<DiagnosisReportRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void rejectsDateRangeWhenStartDateIsAfterEndDate() {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                "customer",
                "C001",
                "客户A",
                "person",
                List.of("P001"),
                LocalDate.parse("2026-05-10"),
                LocalDate.parse("2026-05-01")
        );

        Set<ConstraintViolation<DiagnosisReportRequest>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .contains("startDate must be earlier than or equal to endDate");
    }

    @Test
    void rejectsRequiredBlankFields() {
        DiagnosisReportRequest request = new DiagnosisReportRequest(
                "",
                "",
                null,
                "",
                List.of(),
                null,
                null
        );

        Set<ConstraintViolation<DiagnosisReportRequest>> violations = validator.validate(request);

        assertThat(violations).hasSizeGreaterThanOrEqualTo(5);
    }
}
