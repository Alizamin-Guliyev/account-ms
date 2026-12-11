package az.bank.accountms.service;

import az.bank.accountms.config.AuthUser;
import az.bank.accountms.dto.AccountResponse;
import az.bank.accountms.dto.CreateAccountRequest;
import az.bank.accountms.entity.Account;
import az.bank.accountms.entity.AccountStatus;
import az.bank.accountms.entity.User;
import az.bank.accountms.exception.AccountNotFoundException;
import az.bank.accountms.exception.UserNotFoundException;
import az.bank.accountms.repository.AccountRepository;
import az.bank.accountms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountResponse createAccount(AuthUser authUser, CreateAccountRequest request) {
        User owner = userRepository.findById(authUser.id())
                .orElseThrow(() -> new UserNotFoundException(authUser.email()));

        Account account = new Account();
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setCurrency(request.currency());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        account.setUser(owner);

        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(AuthUser authUser) {
        return accountRepository.findAllByUserIdOrderByIdAsc(authUser.id()).stream()
                .map(AccountResponse::from)
                .toList();
    }

    /**
     * payment-ms bunu Feign ilə çağırır.
     * Bonus (sahiblik yoxlaması): USER yalnız öz hesabını görə bilər, ADMIN hamısını.
     */
    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber, AuthUser authUser) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        if (!authUser.isAdmin() && !account.getUser().getId().equals(authUser.id())) {
            throw new AccessDeniedException("Bu hesab sizə aid deyil: " + accountNumber);
        }
        return AccountResponse.from(account);
    }

    /** AZ + 16 rəqəm, məs. AZ4821093746510293 */
    private String generateUniqueAccountNumber() {
        String number;
        do {
            StringBuilder sb = new StringBuilder("AZ");
            for (int i = 0; i < 16; i++) {
                sb.append(RANDOM.nextInt(10));
            }
            number = sb.toString();
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }
}
