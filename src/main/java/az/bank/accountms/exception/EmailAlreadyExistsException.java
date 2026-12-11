package az.bank.accountms.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Bu email artıq qeydiyyatdan keçib: " + email);
    }
}
