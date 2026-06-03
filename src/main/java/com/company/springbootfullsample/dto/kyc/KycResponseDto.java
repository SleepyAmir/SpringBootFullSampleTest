package com.company.springbootfullsample.dto.kyc;

import com.company.springbootfullsample.model.enums.KycLevel;
import com.company.springbootfullsample.model.enums.KycStatus;

import java.time.LocalDateTime;

public record KycResponseDto(
        Long id,
        KycStatus status,
        KycLevel level,
        String rejectionReason,
        LocalDateTime verifiedAt,
        String verifiedBy,
        Long userId,
        LocalDateTime createdAt
) {}