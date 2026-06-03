package com.company.springbootfullsample.service;

import com.company.springbootfullsample.dto.card.CardCreateDto;
import com.company.springbootfullsample.dto.card.CardResponseDto;
import com.company.springbootfullsample.model.Account;
import com.company.springbootfullsample.model.Card;
import com.company.springbootfullsample.model.enums.AccountStatus;
import com.company.springbootfullsample.model.enums.CardStatus;
import com.company.springbootfullsample.repository.AccountRepository;
import com.company.springbootfullsample.repository.CardRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CardService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    // ========== Issue a new card ==========

    public CardResponseDto issueCard(@NonNull CardCreateDto createDto) {
        log.info("💳 Issuing {} card for account id: {}", createDto.type(), createDto.accountId());

        Account account = accountRepository.findActiveById(createDto.accountId())
                .orElseThrow(() -> new RuntimeException("Account not found: " + createDto.accountId()));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot issue card for a non-active account");
        }

        String rawCvv = generateCvv();

        Card card = Card.builder()
                .cardNumber(generateCardNumber())
                .cvv2(passwordEncoder.encode(rawCvv))
                .type(createDto.type())
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(4))
                .isContactless(true)
                .account(account)
                .build();

        Card saved = cardRepository.save(card);
        log.info("✅ Card issued: {}", maskCardNumber(saved.getCardNumber()));
        return toDto(saved);
    }

    // ========== Read ==========

    @Transactional(readOnly = true)
    public CardResponseDto getCardById(@NonNull Long cardId) {
        Card card = cardRepository.findActiveById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found: " + cardId));
        return toDto(card);
    }

    @Transactional(readOnly = true)
    public List<CardResponseDto> getCardsByAccountId(@NonNull Long accountId) {
        return cardRepository.findAllActiveByAccountId(accountId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CardResponseDto> getCardsByUserId(@NonNull Long userId) {
        return cardRepository.findAllActiveByUserId(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ========== Block / Unblock ==========

    public CardResponseDto blockCard(@NonNull Long cardId) {
        log.info("🔒 Blocking card id: {}", cardId);
        Card card = cardRepository.findActiveById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found: " + cardId));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new IllegalStateException("Card is already blocked");
        }

        card.setStatus(CardStatus.BLOCKED);
        return toDto(cardRepository.save(card));
    }

    public CardResponseDto unblockCard(@NonNull Long cardId) {
        log.info("🔓 Unblocking card id: {}", cardId);
        Card card = cardRepository.findActiveById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found: " + cardId));

        if (card.isExpired()) {
            throw new IllegalStateException("Cannot unblock an expired card");
        }

        card.setStatus(CardStatus.ACTIVE);
        return toDto(cardRepository.save(card));
    }

    // ========== Helpers ==========

    private String generateCardNumber() {
        String number;
        Random random = new Random();
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(random.nextInt(10));
            }
            number = sb.toString();
        } while (cardRepository.existsByCardNumber(number));
        return number;
    }

    private String generateCvv() {
        return String.format("%03d", new Random().nextInt(1000));
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    private CardResponseDto toDto(Card card) {
        return new CardResponseDto(
                card.getId(),
                maskCardNumber(card.getCardNumber()),
                card.getType(),
                card.getStatus(),
                card.getExpiryDate(),
                card.getIsContactless(),
                card.getDailyLimit(),
                card.getMonthlyLimit(),
                card.getAccount().getId(),
                card.getAccount().getAccountNumber(),
                card.getCreatedAt()
        );
    }
}