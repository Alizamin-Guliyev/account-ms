package az.bank.accountms.config;

import az.bank.accountms.entity.Role;

/**
 * Token-dən çıxarılan istifadəçi. SecurityContext-də principal kimi saxlanılır,
 * hər sorğuda bazaya müraciət etməmək üçün.
 */
public record AuthUser(Long id, String email, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
