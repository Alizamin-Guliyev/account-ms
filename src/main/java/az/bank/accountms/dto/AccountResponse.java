package az.bank.accountms.dto;

import az.bank.accountms.entity.Account;
import az.bank.accountms.entity.AccountStatus;
import az.bank.accountms.entity.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        Currency currency,
        BigDecimal balance,
        AccountStatus status,
        Long userId,
        LocalDateTime createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCurrency(),
                account.getBalance(),
                account.getStatus(),
                account.getUser().getId(),
                account.getCreatedAt()
        );
    }
}
