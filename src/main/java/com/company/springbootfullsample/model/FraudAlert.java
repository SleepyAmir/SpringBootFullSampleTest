package com.company.springbootfullsample.model;

import com.company.springbootfullsample.model.enums.FraudRiskLevel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_alerts")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class FraudAlert extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // امتیاز ریسک: 0 (بی‌خطر) تا 100 (خطرناک)
    @Column(name = "risk_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false)
    private FraudRiskLevel riskLevel;
    // ALLOW, REVIEW, CHALLENGE (نیاز به OTP), BLOCK

    // قوانینی که trigger شدند (JSON Array)
    // مثال: ["HIGH_VELOCITY","UNUSUAL_TIME","NEW_DEVICE"]
    @Column(name = "triggered_rules", columnDefinition = "TEXT")
    private String triggeredRules;

    // اطلاعات دستگاه و موقعیت لحظه تراکنش
    @Column(name = "device_fingerprint", length = 200)
    private String deviceFingerprint;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(length = 100)
    private String location;

    // آیا توسط کارمند بررسی شد؟
    @Column(name = "reviewed_by", length = 50)
    private String reviewedBy;

    @Column(name = "review_note", length = 500)
    private String reviewNote;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    // آیا کاربر تأیید کرد که خودش بوده؟
    @Column(name = "user_confirmed")
    private Boolean userConfirmed;

    // ======== RELATIONS ========

    // هر تراکنش یک بررسی تقلب دارد
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false, unique = true)
    private Transaction transaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // ======== HELPER METHODS ========

    public boolean shouldBlock() {
        return riskLevel == FraudRiskLevel.BLOCK;
    }

    public boolean requiresOtp() {
        return riskLevel == FraudRiskLevel.CHALLENGE;
    }

    public boolean isHighRisk() {
        return riskScore.compareTo(new BigDecimal("60")) >= 0;
    }
}
