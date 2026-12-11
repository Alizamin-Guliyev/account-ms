package az.bank.accountms.controller;

import az.bank.accountms.config.AuthUser;
import az.bank.accountms.dto.AccountResponse;
import az.bank.accountms.dto.CreateAccountRequest;
import az.bank.accountms.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "Token sahibinə yeni hesab açır")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Parameter(hidden = true) @AuthenticationPrincipal AuthUser authUser,
                                  @Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(authUser, request);
    }

    @Operation(summary = "Token sahibinin hesabları")
    @GetMapping("/my")
    public List<AccountResponse> myAccounts(@Parameter(hidden = true) @AuthenticationPrincipal AuthUser authUser) {
        return accountService.getMyAccounts(authUser);
    }

    @Operation(summary = "Nömrəyə görə hesab (payment-ms bunu Feign ilə çağırır)")
    @GetMapping("/by-number/{accountNumber}")
    public AccountResponse byNumber(@PathVariable String accountNumber,
                                    @Parameter(hidden = true) @AuthenticationPrincipal AuthUser authUser) {
        return accountService.getByAccountNumber(accountNumber, authUser);
    }
}
