package az.bank.accountms.controller;

import az.bank.accountms.config.AuthUser;
import az.bank.accountms.dto.UserResponse;
import az.bank.accountms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Token sahibinin məlumatı")
    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public UserResponse me(@Parameter(hidden = true) @AuthenticationPrincipal AuthUser authUser) {
        return userService.getCurrentUser(authUser);
    }

    @Operation(summary = "Bütün istifadəçilər (yalnız ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAll() {
        return userService.getAllUsers();
    }
}
