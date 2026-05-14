package com.company.springbootfullsample.repository;

import com.company.springbootfullsample.model.Transaction;
import com.company.springbootfullsample.model.enums.TransactionStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends BaseEntityRepository<Transaction,Long>{


    Optional<Transaction> findByTrackingCode(String trackingCode);

    boolean existsByTrackingCode(String trackingCode);

    // تمام تراکنش‌های یک حساب (چه مبدأ چه مقصد)
    @Query("""
        SELECT t FROM Transaction t
        WHERE (t.fromAccount.id = :accountId OR t.toAccount.id = :accountId)
          AND t.deleted = false
        ORDER BY t.createdAt DESC
    """)
    List<Transaction> findAllByAccountId(@Param("accountId") Long accountId);

    // تراکنش‌های خروجی یک حساب
    @Query("SELECT t FROM Transaction t WHERE t.fromAccount.id = :accountId AND t.deleted = false")
    List<Transaction> findAllOutgoingByAccountId(@Param("accountId") Long accountId);

    // تراکنش‌های ورودی یک حساب
    @Query("SELECT t FROM Transaction t WHERE t.toAccount.id = :accountId AND t.deleted = false")
    List<Transaction> findAllIncomingByAccountId(@Param("accountId") Long accountId);

    // تراکنش‌های یک کارت
    @Query("SELECT t FROM Transaction t WHERE t.card.id = :cardId AND t.deleted = false")
    List<Transaction> findAllByCardId(@Param("cardId") Long cardId);

    // تراکنش‌های با وضعیت مشخص
    List<Transaction> findByStatusAndDeletedFalse(TransactionStatus status);

    // جستجو با بازه زمانی
    @Query("""
        SELECT t FROM Transaction t
        WHERE t.createdAt BETWEEN :start AND :end
          AND t.deleted = false
        ORDER BY t.createdAt DESC
    """)
    List<Transaction> findTransactionsBetweenDates(@Param("start") LocalDateTime start,
                                                   @Param("end") LocalDateTime end);



}
