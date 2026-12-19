package com.aman.minicrm.repository;

import com.aman.minicrm.entity.Deal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DealRepository extends JpaRepository<Deal, Long>, JpaSpecificationExecutor<Deal> {

    // Loads account, contact and owner in one query (avoids N+1 queries).
    @Override
    @EntityGraph(attributePaths = {"account", "contact", "owner"})
    Page<Deal> findAll(Specification<Deal> spec, Pageable pageable);
}