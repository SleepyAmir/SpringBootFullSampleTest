package com.company.springbootfullsample.repository;


import com.company.springbootfullsample.model.Card;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends BaseEntityRepository<Card,Long>{

    Optional<Card> findByCardNumber(String cardNumber);

    boolean existsByCardNumber(String cardNumber);

    @Query("SELECT c FROM Card c WHERE c.account.id = :accountId AND c.deleted = false")
    List<Card> findAllActiveByAccountId(@Param("accountId") Long accountId);

    @Query("SELECT c FROM Card c WHERE c.account.user.id = :userId AND c.deleted = false")
    List<Card> findAllActiveByUserId(@Param("userId") Long userId);

    @Query("SELECT c FROM Card c WHERE c.status = 'ACTIVE' AND c.expiryDate > CURRENT_DATE AND c.deleted = false")
    List<Card> findAllActiveAndValid();




}
