package com.company.springbootfullsample.dto.card;

import com.company.springbootfullsample.model.enums.CardStatus;
import com.company.springbootfullsample.model.enums.CardType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CardResponseDto(
        Long id,
        String cardNumber,
        CardType type,
        CardStatus status,
        LocalDate expiryDate,
        Boolean isContactless,
        BigDecimal dailyLimit,
        BigDecimal monthlyLimit,
        Long accountId,
        String accountNumber,
        LocalDateTime createdAt
) {}