package az.bank.accountms.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String accountNumber) {
        super("Hesab tapılmadı: " + accountNumber);
    }
}
