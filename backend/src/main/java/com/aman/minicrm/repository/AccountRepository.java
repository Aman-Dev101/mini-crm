package com.aman.minicrm.repository;

import com.aman.minicrm.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // The entity graph loads each owner in the same query, which avoids the N+1 problem.
    @EntityGraph(attributePaths = "owner")
    Page<Account> findByNameContainingIgnoreCase(String name, Pageable pageable);
}