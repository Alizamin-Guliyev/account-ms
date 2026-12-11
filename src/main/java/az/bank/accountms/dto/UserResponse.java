package az.bank.accountms.dto;

import az.bank.accountms.entity.Role;
import az.bank.accountms.entity.User;

import java.time.LocalDateTime;

/** Şifrə sahəsi qəsdən yoxdur. */
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
