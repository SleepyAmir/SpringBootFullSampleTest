package com.company.springbootfullsample.repository;

import com.company.springbootfullsample.model.Branch;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface BranchRepository extends BaseEntityRepository<Branch, Long>{


    Optional<Branch> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT b FROM Branch b WHERE b.deleted = false")
    List<Branch> findAllActive();

    @Query("SELECT b FROM Branch b WHERE b.isActive = true AND b.deleted = false")
    List<Branch> findAllActiveAndOpen();

}
