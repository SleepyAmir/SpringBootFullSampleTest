package com.company.springbootfullsample.dto.transaction;

import com.company.springbootfullsample.model.enums.TransactionStatus;
import com.company.springbootfullsample.model.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDto(
        Long id,
        String trackingCode,
        BigDecimal amount,
        String currency,
        TransactionType type,
        TransactionStatus status,
        String description,
        String fromAccountNumber,
        String toAccountNumber,
        LocalDateTime createdAt
) {}