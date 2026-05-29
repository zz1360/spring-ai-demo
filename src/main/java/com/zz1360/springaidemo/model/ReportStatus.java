package com.zz1360.springaidemo.model;

public enum ReportStatus {
    PENDING("报告未生成"),
    GENERATED("报告已生成");

    private final String displayName;

    ReportStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
