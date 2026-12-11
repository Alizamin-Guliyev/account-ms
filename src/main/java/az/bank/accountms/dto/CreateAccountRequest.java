package az.bank.accountms.dto;

import az.bank.accountms.entity.Currency;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotNull Currency currency
) {
}
