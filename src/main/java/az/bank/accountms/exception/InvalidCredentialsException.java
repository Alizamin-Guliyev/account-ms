package az.bank.accountms.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Email və ya şifrə yanlışdır");
    }
}
