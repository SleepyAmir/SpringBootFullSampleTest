package com.company.springbootfullsample.dto.account;

import com.company.springbootfullsample.model.enums.AccountType;
import jakarta.validation.constraints.NotNull;

public record AccountCreateDto(
        @NotNull(message = "account type is required")
        AccountType type,

        String alias
) {}