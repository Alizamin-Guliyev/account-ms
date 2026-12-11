package az.bank.accountms.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
