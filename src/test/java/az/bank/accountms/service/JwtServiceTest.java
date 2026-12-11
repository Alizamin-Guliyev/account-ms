package az.bank.accountms.service;

import az.bank.accountms.config.AuthUser;
import az.bank.accountms.entity.Role;
import az.bank.accountms.entity.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET =
            "c3VwZXItc2VjcmV0LWtleS1mb3ItYWNjb3VudC1tcy1qd3Qtc2lnbmluZy0yMDI2LWJhbmstYXBw";

    private final JwtService jwtService = new JwtService(SECRET, 3600);

    @Test
    void generatedTokenContainsEmailUserIdAndRole() {
        User user = new User();
        user.setId(42L);
        user.setEmail("ali@bank.az");
        user.setRole(Role.ADMIN);

        AuthUser parsed = jwtService.validateAndParse(jwtService.generateToken(user));

        assertThat(parsed.id()).isEqualTo(42L);
        assertThat(parsed.email()).isEqualTo("ali@bank.az");
        assertThat(parsed.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void tamperedTokenIsRejected() {
        User user = new User();
        user.setId(1L);
        user.setEmail("ali@bank.az");
        user.setRole(Role.USER);
        String token = jwtService.generateToken(user);
        // Başqa secret ilə imzalanmış token qəbul olunmamalıdır
        JwtService otherKey = new JwtService(
                "YW5vdGhlci1zZWNyZXQta2V5LXRoYXQtaXMtYXQtbGVhc3QtMzItYnl0ZXMtbG9uZw==", 3600);
        String forged = otherKey.generateToken(user);

        assertThatThrownBy(() -> jwtService.validateAndParse(forged))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> jwtService.validateAndParse(token.substring(0, token.length() - 6) + "AAAAAA"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -10);
        User user = new User();
        user.setId(1L);
        user.setEmail("ali@bank.az");
        user.setRole(Role.USER);

        assertThatThrownBy(() -> shortLived.validateAndParse(shortLived.generateToken(user)))
                .isInstanceOf(JwtException.class);
    }
}
