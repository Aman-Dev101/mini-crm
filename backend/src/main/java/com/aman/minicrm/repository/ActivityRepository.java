package com.aman.minicrm.repository;

import com.aman.minicrm.entity.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    // Spring derives the query from the method name: WHERE deal.id = ?
    @EntityGraph(attributePaths = "user")
    Page<Activity> findByDealId(Long dealId, Pageable pageable);
}