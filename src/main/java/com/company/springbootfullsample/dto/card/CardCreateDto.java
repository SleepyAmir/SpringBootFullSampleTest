package com.company.springbootfullsample.dto.card;

import com.company.springbootfullsample.model.enums.CardType;
import jakarta.validation.constraints.NotNull;

public record CardCreateDto(
        @NotNull(message = "Account ID is required")
        Long accountId,

        @NotNull(message = "Card type is required")
        CardType type
) {}