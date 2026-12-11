package az.bank.accountms.service;

import az.bank.accountms.dto.AuthResponse;
import az.bank.accountms.dto.LoginRequest;
import az.bank.accountms.dto.RegisterRequest;
import az.bank.accountms.dto.UserResponse;
import az.bank.accountms.entity.Role;
import az.bank.accountms.entity.User;
import az.bank.accountms.exception.EmailAlreadyExistsException;
import az.bank.accountms.exception.InvalidCredentialsException;
import az.bank.accountms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password())); // BCrypt hash
        user.setRole(Role.USER); // qeydiyyatda rol həmişə USER

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationSeconds());
    }
}
