package org.ndviet.testing.shared;

import java.time.Instant;

public record ErrorResponse(String errorCode, String message, Instant timestamp, String path) {
}
