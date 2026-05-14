package com.company.springbootfullsample.service;

import com.company.springbootfullsample.dto.transaction.TransferRequestDto;
import com.company.springbootfullsample.dto.transaction.TransactionResponseDto;
import com.company.springbootfullsample.model.Account;
import com.company.springbootfullsample.model.Transaction;
import com.company.springbootfullsample.model.enums.AccountStatus;
import com.company.springbootfullsample.model.enums.TransactionStatus;
import com.company.springbootfullsample.model.enums.TransactionType;
import com.company.springbootfullsample.repository.AccountRepository;
import com.company.springbootfullsample.repository.TransactionRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    // ========== Transfer between two accounts ==========

    public TransactionResponseDto transfer(@NonNull TransferRequestDto request) {
        log.info("💸 Transfer from {} to {} amount: {}",
                request.fromAccountNumber(), request.toAccountNumber(), request.amount());

        Account from = getActiveAccount(request.fromAccountNumber());
        Account to = getActiveAccount(request.toAccountNumber());

        validateTransfer(from, request.amount());

        from.withdraw(request.amount());
        to.deposit(request.amount());

        accountRepository.save(from);
        accountRepository.save(to);

        Transaction tx = Transaction.builder()
                .trackingCode(generateTrackingCode())
                .amount(request.amount())
                .currency("IRR")
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .description(request.description())
                .fromAccount(from)
                .toAccount(to)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("✅ Transfer completed. Tracking: {}", saved.getTrackingCode());
        return toDto(saved);
    }

    // ========== Deposit to an account ==========

    public TransactionResponseDto deposit(@NonNull String accountNumber,
                                          @NonNull BigDecimal amount,
                                          String description) {
        log.info("💰 Deposit to {} amount: {}", accountNumber, amount);

        if (amount.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Deposit amount must be at least 1");
        }

        Account account = getActiveAccount(accountNumber);
        account.deposit(amount);
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .trackingCode(generateTrackingCode())
                .amount(amount)
                .currency("IRR")
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.COMPLETED)
                .description(description)
                .toAccount(account)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("✅ Deposit completed. Tracking: {}", saved.getTrackingCode());
        return toDto(saved);
    }

    // ========== Withdraw from an account ==========

    public TransactionResponseDto withdraw(@NonNull String accountNumber,
                                           @NonNull BigDecimal amount,
                                           String description) {
        log.info("🏧 Withdraw from {} amount: {}", accountNumber, amount);

        Account account = getActiveAccount(accountNumber);
        validateTransfer(account, amount);

        account.withdraw(amount);
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .trackingCode(generateTrackingCode())
                .amount(amount)
                .currency("IRR")
                .type(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.COMPLETED)
                .description(description)
                .fromAccount(account)
                .build();

        Transaction saved = transactionRepository.save(tx);
        log.info("✅ Withdrawal completed. Tracking: {}", saved.getTrackingCode());
        return toDto(saved);
    }

    // ========== Read ==========

    @Transactional(readOnly = true)
    public TransactionResponseDto getByTrackingCode(@NonNull String trackingCode) {
        Transaction tx = transactionRepository.findByTrackingCode(trackingCode)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + trackingCode));
        return toDto(tx);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getTransactionsByAccountId(@NonNull Long accountId) {
        return transactionRepository.findAllByAccountId(accountId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getTransactionsByAccountNumber(@NonNull String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        return getTransactionsByAccountId(account.getId());
    }

    // ========== Helpers ==========

    private Account getActiveAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

        if (account.isDeleted()) {
            throw new IllegalStateException("Account is deleted: " + accountNumber);
        }
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active: " + accountNumber);
        }
        return account;
    }

    private void validateTransfer(Account from, BigDecimal amount) {
        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance in account: " + from.getAccountNumber());
        }
        if (amount.compareTo(from.getDailyTransferLimit()) > 0) {
            throw new IllegalStateException("Amount exceeds daily transfer limit");
        }
    }

    private String generateTrackingCode() {
        String code;
        do {
            code = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        } while (transactionRepository.existsByTrackingCode(code));
        return code;
    }

    private TransactionResponseDto toDto(Transaction tx) {
        return new TransactionResponseDto(
                tx.getId(),
                tx.getTrackingCode(),
                tx.getAmount(),
                tx.getCurrency(),
                tx.getType(),
                tx.getStatus(),
                tx.getDescription(),
                tx.getFromAccount() != null ? tx.getFromAccount().getAccountNumber() : null,
                tx.getToAccount() != null ? tx.getToAccount().getAccountNumber() : null,
                tx.getCreatedAt()
        );
    }
}