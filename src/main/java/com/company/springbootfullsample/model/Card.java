package com.company.springbootfullsample.model;


import com.company.springbootfullsample.model.enums.CardStatus;
import com.company.springbootfullsample.model.enums.CardType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "cards")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Card extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number", nullable = false, unique = true, length = 16)
    private String cardNumber;

    // CVV2 باید هش شده ذخیره شود
    @Column(name = "cvv2", nullable = false, length = 100)
    private String cvv2;

    // PIN هش شده (bcrypt)
    @Column(name = "pin", length = 100)
    private String pin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType type; // DEBIT, CREDIT

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private CardStatus status = CardStatus.ACTIVE; // ACTIVE, BLOCKED, EXPIRED

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "is_contactless")
    @Builder.Default
    private Boolean isContactless = true;

    // Fraud Detection: سقف تراکنش روزانه و ماهانه
    @Column(name = "daily_limit", precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal dailyLimit = new BigDecimal("10000000");

    @Column(name = "monthly_limit", precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal monthlyLimit = new BigDecimal("50000000");

    // مقدار مصرف شده در ماه جاری
    @Column(name = "monthly_spent", precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal monthlySpent = BigDecimal.ZERO;

    // ======== RELATIONS ========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL)
    private List<Transaction> transactions;

    // ======== HELPER METHODS ========

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    public boolean isUsable() {
        return status == CardStatus.ACTIVE && !isExpired();
    }

    public boolean hasEnoughDailyLimit(BigDecimal amount) {
        // این مقدار باید با جمع تراکنش‌های امروز بررسی شود (در Service)
        return dailyLimit.compareTo(amount) >= 0;
    }
}
