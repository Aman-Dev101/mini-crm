package com.aman.minicrm.repository;

import com.aman.minicrm.dto.StageTotal;
import com.aman.minicrm.entity.Deal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DealRepository extends JpaRepository<Deal, Long>, JpaSpecificationExecutor<Deal> {

    // Loads account, contact and owner in one query (avoids N+1 queries).
    @Override
    @EntityGraph(attributePaths = {"account", "contact", "owner"})
    Page<Deal> findAll(Specification<Deal> spec, Pageable pageable);

    // One GROUP BY query: the database does the counting and summing.
    @Query("""
            SELECT new com.aman.minicrm.dto.StageTotal(d.stage, COUNT(d), SUM(d.amount))
            FROM Deal d
            GROUP BY d.stage
            """)
    List<StageTotal> totalsByStage();

    @Query("""
            SELECT new com.aman.minicrm.dto.StageTotal(d.stage, COUNT(d), SUM(d.amount))
            FROM Deal d
            WHERE d.owner.id = :ownerId
            GROUP BY d.stage
            """)
    List<StageTotal> totalsByStageForOwner(@Param("ownerId") Long ownerId);
}