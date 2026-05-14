package com.company.springbootfullsample.service;

import com.company.springbootfullsample.dto.account.AccountCreateDto;
import com.company.springbootfullsample.dto.account.AccountResponseDto;
import com.company.springbootfullsample.model.Account;
import com.company.springbootfullsample.model.User;
import com.company.springbootfullsample.model.enums.AccountStatus;
import com.company.springbootfullsample.repository.AccountRepository;
import com.company.springbootfullsample.repository.UserRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // ========== Create ==========

    public AccountResponseDto createAccount(@NonNull Long userId,
                                            @NonNull AccountCreateDto createDto) {
        log.info("✨ Creating account for user id: {}", userId);

        User user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .type(createDto.type())
                .alias(createDto.alias())
                .balance(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .user(user)
                .build();

        Account saved = accountRepository.save(account);
        log.info("✅ account created: {}", saved.getAccountNumber());
        return toDto(saved);
    }

    // ========== Read ==========

    @Transactional(readOnly = true)
    public AccountResponseDto getAccountById(@NonNull Long accountId) {
        Account account = accountRepository.findActiveById(accountId)
                .orElseThrow(() -> new RuntimeException("account not found: " + accountId));
        return toDto(account);
    }

    @Transactional(readOnly = true)
    public AccountResponseDto getAccountByNumber(@NonNull String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("account not found: " + accountNumber));
        return toDto(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDto> getAccountsByUserId(@NonNull Long userId) {
        return accountRepository.findByUserIdAndDeletedFalse(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ========== Status ==========

    public AccountResponseDto freezeAccount(@NonNull Long accountId) {
        Account account = accountRepository.findActiveById(accountId)
                .orElseThrow(() -> new RuntimeException("account not found: " + accountId));
        account.setStatus(AccountStatus.FROZEN);
        return toDto(accountRepository.save(account));
    }

    public AccountResponseDto activateAccount(@NonNull Long accountId) {
        Account account = accountRepository.findActiveById(accountId)
                .orElseThrow(() -> new RuntimeException("account not found: " + accountId));
        account.setStatus(AccountStatus.ACTIVE);
        return toDto(accountRepository.save(account));
    }

    // ========== Helpers ==========

    private String generateAccountNumber() {
        String number;
        do {
            number = "IR" + String.format("%024d", new Random().nextLong(1_000_000_000_000_000_000L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private AccountResponseDto toDto(Account a) {
        return new AccountResponseDto(
                a.getId(),
                a.getAccountNumber(),
                a.getType(),
                a.getBalance(),
                a.getStatus(),
                a.getAlias(),
                a.getDailyTransferLimit(),
                a.getMonthlyTransferLimit(),
                a.getUser().getId(),
                a.getUser().getUsername(),
                a.getCreatedAt()
        );
    }
}