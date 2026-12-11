# account-ms

İstifadəçilər və bank hesabları üçün mikroservis. Spring Boot 3.5, Java 21, Spring Security + JWT (jjwt), PostgreSQL, Gradle.

- Port: **8081**
- Baza: PostgreSQL `accountdb` (host portu **5432**)
- Swagger UI: http://localhost:8081/swagger-ui.html

## Qaldırma

```bash
docker compose up --build -d
```

Bu əmr `account-db` (PostgreSQL) və `account-ms` konteynerlərini qaldırır. `data.sql` avtomatik işləyir.

Dayandırmaq:

```bash
docker compose down        # konteynerləri silir, data qalır
docker compose down -v     # data da silinir (data.sql növbəti dəfə təmiz bazaya yazılır)
```

IntelliJ-dən lokal işə salmaq üçün yalnız bazanı qaldırın (`docker compose up -d account-db`) və `AccountMsApplication`-ı Run edin.

## Test istifadəçiləri

Hamısının şifrəsi: **`Password123`**

| Email | Rol | Hesablar |
|---|---|---|
| admin@bank.az | ADMIN | AZ1000000000000008 (EUR, ACTIVE) |
| ali@bank.az | USER | AZ1000000000000001 (AZN, ACTIVE), AZ1000000000000002 (USD, ACTIVE) |
| leyla@bank.az | USER | AZ1000000000000003 (AZN, ACTIVE), AZ1000000000000004 (EUR, ACTIVE) |
| rashad@bank.az | USER | AZ1000000000000005 (AZN, **BLOCKED**), AZ1000000000000006 (USD, ACTIVE) |
| nigar@bank.az | USER | AZ1000000000000007 (AZN, **CLOSED**) |

## Endpoint-lər

| Metod | URL | Kim | Təsvir |
|---|---|---|---|
| POST | /api/auth/register | hamı | Qeydiyyat, rol USER |
| POST | /api/auth/login | hamı | JWT qaytarır |
| GET | /api/users/me | USER, ADMIN | Token sahibi |
| GET | /api/users | ADMIN | Bütün istifadəçilər |
| POST | /api/accounts | USER, ADMIN | Yeni hesab (`{"currency":"AZN"}`) |
| GET | /api/accounts/my | USER, ADMIN | Öz hesabları |
| GET | /api/accounts/by-number/{n} | USER, ADMIN | Nömrəyə görə hesab (USER yalnız öz hesabını görür, əks halda 403) |

Login cavabı:

```json
{ "accessToken": "eyJhbGciOiJIUzI1NiJ9...", "tokenType": "Bearer", "expiresIn": 3600 }
```

Swagger-də token-i **Authorize** düyməsinə yazın (yalnız token-in özü, `Bearer` sözü olmadan).

## Security

- `SecurityFilterChain`: CSRF söndürülüb, session `STATELESS`.
- Açıq yollar: `/api/auth/**`, `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`.
- `BCryptPasswordEncoder`; şifrə bazada hash kimi saxlanılır.
- `JwtService`: `sub` = email, claim-lər `userId`, `role`; müddət 1 saat; secret `application.yml`/`JWT_SECRET`-dən.
- `JwtAuthenticationFilter` (`OncePerRequestFilter`) token-i yoxlayıb `SecurityContext`-ə qoyur.
- `GET /api/users` yalnız ADMIN: həm `requestMatchers`, həm də `@PreAuthorize`.
- `RestAuthenticationEntryPoint` → 401 JSON, `RestAccessDeniedHandler` → 403 JSON.
- `RequestIdFilter`: `X-Request-Id` başlığı log-a yazılır (log pattern-də `[requestId=...]`).

Xəta formatı (hər iki servisdə eyni):

```json
{ "status": 401, "message": "Autentifikasiya tələb olunur: token yoxdur", "timestamp": "2026-12-11T12:00:00Z", "path": "/api/accounts/my" }
```

## Konfiqurasiya (environment dəyişənləri)

| Dəyişən | Default |
|---|---|
| SERVER_PORT | 8081 |
| DB_URL | jdbc:postgresql://localhost:5432/accountdb |
| DB_USERNAME / DB_PASSWORD | postgres / postgres |
| JWT_SECRET | (Base64, application.yml-da dev dəyəri) |
| JWT_EXPIRATION_SECONDS | 3600 |

## Testlər

```bash
./gradlew test
```
