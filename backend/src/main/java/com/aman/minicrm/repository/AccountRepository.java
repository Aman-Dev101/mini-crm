package com.aman.minicrm.repository;

import com.aman.minicrm.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    @EntityGraph(attributePaths = "owner")
    Page<Account> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Page<Account> findByNameContainingIgnoreCaseAndOwnerId(String name, Long ownerId, Pageable pageable);
}