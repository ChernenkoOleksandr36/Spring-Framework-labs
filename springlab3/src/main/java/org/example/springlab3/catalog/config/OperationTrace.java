package org.example.springlab3.catalog.config;

import java.time.LocalTime;
import java.util.UUID;

public class OperationTrace {
    private final String traceId = UUID.randomUUID().toString().substring(0, 8);
    private final LocalTime createdAt = LocalTime.now();

    public String describe(String action) {
        return "[" + createdAt.withNano(0) + "] " + action + " (prototype id=" + traceId + ")";
    }
}
