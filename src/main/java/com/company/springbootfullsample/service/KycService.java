package com.company.springbootfullsample.service;

import com.company.springbootfullsample.dto.kyc.KycResponseDto;
import com.company.springbootfullsample.model.KycVerification;
import com.company.springbootfullsample.model.User;
import com.company.springbootfullsample.model.enums.KycLevel;
import com.company.springbootfullsample.model.enums.KycStatus;
import com.company.springbootfullsample.repository.KycVerificationRepository;
import com.company.springbootfullsample.repository.UserRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class KycService {

    private final KycVerificationRepository kycRepository;
    private final UserRepository userRepository;

    // ========== Submit KYC ==========

    public KycResponseDto submitKyc(@NonNull Long userId,
                                    String nationalIdImagePath,
                                    String selfieImagePath) {
        log.info("📋 Submitting KYC for user id: {}", userId);

        if (kycRepository.existsByUserId(userId)) {
            throw new IllegalStateException("KYC already submitted for user: " + userId);
        }

        User user = userRepository.findActiveById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        KycVerification kyc = KycVerification.builder()
                .user(user)
                .status(KycStatus.DOCUMENT_UPLOADED)
                .level(KycLevel.BASIC)
                .nationalIdImagePath(nationalIdImagePath)
                .selfieImagePath(selfieImagePath)
                .build();

        KycVerification saved = kycRepository.save(kyc);
        log.info("✅ KYC submitted for user: {}", userId);
        return toDto(saved);
    }

    // ========== Read ==========

    @Transactional(readOnly = true)
    public KycResponseDto getKycByUserId(@NonNull Long userId) {
        KycVerification kyc = kycRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("KYC not found for user: " + userId));
        return toDto(kyc);
    }

    @Transactional(readOnly = true)
    public List<KycResponseDto> getPendingReviews() {
        return kycRepository.findAllPendingReview()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ========== Review (Admin) ==========

    public KycResponseDto approveKyc(@NonNull Long kycId,
                                     @NonNull String reviewerUsername,
                                     @NonNull KycLevel level) {
        log.info("✅ Approving KYC id: {} by: {}", kycId, reviewerUsername);

        KycVerification kyc = kycRepository.findActiveById(kycId)
                .orElseThrow(() -> new RuntimeException("KYC not found: " + kycId));

        kyc.setStatus(KycStatus.APPROVED);
        kyc.setLevel(level);
        kyc.setVerifiedAt(LocalDateTime.now());
        kyc.setVerifiedBy(reviewerUsername);

        return toDto(kycRepository.save(kyc));
    }

    public KycResponseDto rejectKyc(@NonNull Long kycId,
                                    @NonNull String reviewerUsername,
                                    @NonNull String reason) {
        log.info("❌ Rejecting KYC id: {} by: {}", kycId, reviewerUsername);

        KycVerification kyc = kycRepository.findActiveById(kycId)
                .orElseThrow(() -> new RuntimeException("KYC not found: " + kycId));

        kyc.setStatus(KycStatus.REJECTED);
        kyc.setRejectionReason(reason);
        kyc.setVerifiedBy(reviewerUsername);
        kyc.setVerifiedAt(LocalDateTime.now());

        return toDto(kycRepository.save(kyc));
    }

    // ========== Helpers ==========

    private KycResponseDto toDto(KycVerification kyc) {
        return new KycResponseDto(
                kyc.getId(),
                kyc.getStatus(),
                kyc.getLevel(),
                kyc.getRejectionReason(),
                kyc.getVerifiedAt(),
                kyc.getVerifiedBy(),
                kyc.getUser().getId(),
                kyc.getCreatedAt()
        );
    }
}