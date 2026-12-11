package az.bank.accountms.dto;

import java.time.Instant;

/** Hər iki servisdə eyni xəta formatı: status, message, timestamp, path. */
public record ErrorResponse(
        int status,
        String message,
        Instant timestamp,
        String path
) {
    public static ErrorResponse of(int status, String message, String path) {
        return new ErrorResponse(status, message, Instant.now(), path);
    }
}
