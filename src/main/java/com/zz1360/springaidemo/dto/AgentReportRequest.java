package com.zz1360.springaidemo.dto;

import jakarta.validation.constraints.NotBlank;

public record AgentReportRequest(
        @NotBlank String message
) {
}
