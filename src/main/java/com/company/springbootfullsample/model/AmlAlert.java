package com.company.springbootfullsample.model;


import com.company.springbootfullsample.model.enums.AlertSeverity;
import com.company.springbootfullsample.model.enums.AlertStatus;
import com.company.springbootfullsample.model.enums.AmlAlertType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "aml_alerts")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class AmlAlert extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AmlAlertType type;
    // LARGE_TRANSACTION - تراکنش بزرگ‌تر از آستانه قانونی
    // RAPID_TRANSACTIONS - تراکنش‌های پرتعداد در بازه کوتاه
    // ROUND_AMOUNT      - مبالغ گرد مشکوک
    // STRUCTURING       - تقسیم عمدی مبلغ برای فرار از گزارش
    // UNUSUAL_PATTERN   - الگوی غیرعادی نسبت به تاریخچه کاربر

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertSeverity severity; // LOW, MEDIUM, HIGH, CRITICAL

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AlertStatus status = AlertStatus.OPEN;
    // OPEN, INVESTIGATING, CLEARED, REPORTED_TO_AUTHORITY

    @Column(name = "risk_score", precision = 5, scale = 2)
    private BigDecimal riskScore; // 0 تا 100

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "investigator_note", length = 1000)
    private String investigatorNote;

    @Column(name = "investigator_username", length = 50)
    private String investigatorUsername;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    // ======== RELATIONS ========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;

    // ======== HELPER METHODS ========

    public boolean isCritical() {
        return severity == AlertSeverity.CRITICAL;
    }

    public boolean requiresImmediateAction() {
        return (severity == AlertSeverity.HIGH || severity == AlertSeverity.CRITICAL)
                && status == AlertStatus.OPEN;
    }
}
