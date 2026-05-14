package com.company.springbootfullsample.repository;

import com.company.springbootfullsample.model.Account;
import com.company.springbootfullsample.model.enums.AccountStatus;
import com.company.springbootfullsample.model.enums.AccountType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends BaseEntityRepository<Account,Long>{


    // ========== Find by Key ==========
    Optional<Account> findByAccountNumber(String accountNumber);
    boolean existsByAccountNumber(String accountNumber);


    // ========== User-based ==========
    List<Account> findByUserIdAndDeletedFalse(Long userId);

    @Query("SELECT a FROM Account a WHERE a.user.id = :userId AND a.deleted = false")
    List<Account> findAllActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.user.id = :userId AND a.deleted = false")
    long countActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT a FROM Account a WHERE a.user.id = :userId AND a.status = :status AND a.deleted = false")
    List<Account> findByUserIdAndStatus(@Param("userId") Long userId,
                                        @Param("status") AccountStatus status);


    // ========== Status ==========
    List<Account> findByStatusAndDeletedFalse(AccountStatus status);

    @Query("SELECT a FROM Account a WHERE a.status = :status AND a.deleted = false")
    List<Account> findAllActiveByStatus(@Param("status") AccountStatus status);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.status = :status AND a.deleted = false")
    long countByStatus(@Param("status") AccountStatus status);


    // ========== Type ==========
    List<Account> findByTypeAndDeletedFalse(AccountType type);

    @Query("SELECT a FROM Account a WHERE a.type = :type AND a.deleted = false")
    List<Account> findAllActiveByType(@Param("type") AccountType type);

    @Query("SELECT a FROM Account a WHERE a.type = :type AND a.status = 'ACTIVE' AND a.deleted = false")
    List<Account> findActiveByType(@Param("type") AccountType type);

    // ========== Branch ==========
    @Query("SELECT a FROM Account a WHERE a.branch.id = :branchId AND a.deleted = false")
    List<Account> findAllByBranchId(@Param("branchId") Long branchId);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.branch.id = :branchId AND a.deleted = false")
    long countByBranchId(@Param("branchId") Long branchId);

    // ========== Balance ==========
    @Query("SELECT a FROM Account a WHERE a.balance >= :minBalance AND a.deleted = false")
    List<Account> findActiveWithBalanceGreaterThanEqual(@Param("minBalance") BigDecimal minBalance);

    @Query("SELECT a FROM Account a WHERE a.balance < :threshold AND a.deleted = false AND a.status = 'ACTIVE'")
    List<Account> findActiveLowBalance(@Param("threshold") BigDecimal threshold);

    // ========== Alias (نام مستعار حساب) ==========
    @Query("SELECT a FROM Account a WHERE a.alias LIKE %:alias% AND a.deleted = false")
    List<Account> searchByAlias(@Param("alias") String alias);

    // ========== Complex Filters ==========
    @Query("SELECT a FROM Account a WHERE " +
            "(:userId IS NULL OR a.user.id = :userId) AND " +
            "(:status IS NULL OR a.status = :status) AND " +
            "(:type IS NULL OR a.type = :type) AND " +
            "a.deleted = false")
    List<Account> filterAccounts(@Param("userId") Long userId,
                                 @Param("status") AccountStatus status,
                                 @Param("type") AccountType type);

    // ========== Pagination ==========
    @Query("SELECT a FROM Account a WHERE a.deleted = false ORDER BY a.createdAt DESC")
    Page<Account> findAllActive(Pageable pageable);


    Page<Account> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);
}
