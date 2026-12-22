package com.uce.brainForge.backEnd.analytics.application.query.dto;

public record ReportDocument(
        String filename,
        String contentType,
        byte[] content
) {
}
