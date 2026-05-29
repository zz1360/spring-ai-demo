package com.zz1360.springaidemo.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DiagnosisReportRequest(
        @NotBlank String diagnosisObjectType,
        @NotBlank String diagnosisObjectId,
        String diagnosisObjectName,
        @NotBlank String attributionObjectType,
        List<String> attributionObjectIds,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {

    @AssertTrue(message = "startDate must be earlier than or equal to endDate")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !startDate.isAfter(endDate);
    }
}
