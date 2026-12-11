package az.bank.accountms.controller;

import az.bank.accountms.dto.AuthResponse;
import az.bank.accountms.dto.LoginRequest;
import az.bank.accountms.dto.RegisterRequest;
import az.bank.accountms.dto.UserResponse;
import az.bank.accountms.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@SecurityRequirements // bu endpoint-lər token tələb etmir
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Qeydiyyat (rol avtomatik USER olur)")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Login: email + şifrə, cavabda JWT")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
