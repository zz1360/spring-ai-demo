package com.zz1360.springaidemo.model;

public record AttributionObjectOption(
        String objectType,
        String objectId,
        String objectName
) {

    public String label() {
        return objectName + " (" + objectId + ")";
    }
}
