package com.company.springbootfullsample.model;

import com.company.springbootfullsample.model.enums.TransactionStatus;
import com.company.springbootfullsample.model.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Transaction extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // کد پیگیری یکتا
    @Column(name = "tracking_code", nullable = false, unique = true, length = 30)
    private String trackingCode;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(length = 5)
    @Builder.Default
    private String currency = "IRR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type; // DEPOSIT, WITHDRAWAL, TRANSFER, CARD_PAYMENT, REFUND

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;
    // PENDING, COMPLETED, FAILED, BLOCKED, REVERSED

    @Column(length = 300)
    private String description;

    // شماره مرجع در شبکه بانکی
    @Column(name = "reference_no", length = 50)
    private String referenceNo;

    // Analytics: دسته‌بندی خودکار برای تحلیل هزینه‌ها
    @Column(name = "spending_category", length = 50)
    private String spendingCategory;
    // FOOD, SHOPPING, TRANSPORT, LOAN_PAYMENT, SALARY, OTHER

    // Fraud Detection: اطلاعات دستگاه و موقعیت
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "device_fingerprint", length = 200)
    private String deviceFingerprint;

    @Column(length = 100)
    private String location;

    // ======== RELATIONS ========

    // برای انتقال: حساب مبدأ (برای واریز null است)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    // برای انتقال: حساب مقصد (برای برداشت null است)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    // اگر تراکنش از طریق کارت باشد
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private Card card;

    // اگر این تراکنش پرداخت قسط وام باشد
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_installment_id")
    private LoanInstallment loanInstallment;

    // Fraud Detection: نتیجه بررسی تقلب
    @OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL)
    private FraudAlert fraudAlert;

    // AML: هشدارهای ضد پولشویی مرتبط
    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL)
    private List<AmlAlert> amlAlerts;

    @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL)
    private List<Notification> notifications;

    // ======== HELPER METHODS ========

    public boolean isCompleted() {
        return status == TransactionStatus.COMPLETED;
    }

    public boolean isBlocked() {
        return status == TransactionStatus.BLOCKED;
    }
}
