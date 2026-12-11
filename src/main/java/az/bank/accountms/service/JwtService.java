package az.bank.accountms.service;

import az.bank.accountms.config.AuthUser;
import az.bank.accountms.entity.Role;
import az.bank.accountms.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationSeconds;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-seconds}") long expirationSeconds) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationSeconds = expirationSeconds;
    }

    /** sub = email, əlavə claim-lər: userId, role. Müddət: jwt.expiration-seconds (1 saat). */
    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .signWith(key)
                .compact();
    }

    /**
     * Token-i yoxlayır (imza + müddət) və istifadəçini qaytarır.
     *
     * @throws JwtException token etibarsız və ya vaxtı keçibsə
     */
    public AuthUser validateAndParse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object userId = claims.get("userId");
        String role = claims.get("role", String.class);
        if (!(userId instanceof Number) || role == null || claims.getSubject() == null) {
            throw new JwtException("Token-də tələb olunan claim-lər yoxdur");
        }
        return new AuthUser(((Number) userId).longValue(), claims.getSubject(), Role.valueOf(role));
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}
