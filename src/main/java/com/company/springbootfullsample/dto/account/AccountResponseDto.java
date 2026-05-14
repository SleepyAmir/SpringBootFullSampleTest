package com.company.springbootfullsample.dto.account;

import com.company.springbootfullsample.model.enums.AccountStatus;
import com.company.springbootfullsample.model.enums.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponseDto(
        Long id,
        String accountNumber,
        AccountType type,
        BigDecimal balance,
        AccountStatus status,
        String alias,
        BigDecimal dailyTransferLimit,
        BigDecimal monthlyTransferLimit,
        Long userId,
        String username,
        LocalDateTime createdAt
) {}