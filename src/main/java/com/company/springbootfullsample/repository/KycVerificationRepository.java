package com.company.springbootfullsample.repository;

import com.company.springbootfullsample.model.KycVerification;
import com.company.springbootfullsample.model.enums.KycStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface KycVerificationRepository extends BaseEntityRepository<KycVerification, Long>{


    Optional<KycVerification> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<KycVerification> findByStatusAndDeletedFalse(KycStatus status);

    @Query("SELECT k FROM KycVerification k WHERE k.status = 'UNDER_REVIEW' AND k.deleted = false")
    List<KycVerification> findAllPendingReview();



}
