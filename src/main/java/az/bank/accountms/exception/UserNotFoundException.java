package az.bank.accountms.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String email) {
        super("İstifadəçi tapılmadı: " + email);
    }
}
