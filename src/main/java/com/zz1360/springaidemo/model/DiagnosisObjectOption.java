package com.zz1360.springaidemo.model;

public record DiagnosisObjectOption(
        String objectType,
        String objectId,
        String objectName
) {

    public String key() {
        return objectType + "|" + objectId + "|" + objectName;
    }

    public String label() {
        return objectName + " (" + objectType + " / " + objectId + ")";
    }
}
