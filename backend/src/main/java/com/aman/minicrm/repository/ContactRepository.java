package com.aman.minicrm.repository;

import com.aman.minicrm.entity.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    @EntityGraph(attributePaths = "account")
    @Query("""
            SELECT c FROM Contact c
            WHERE LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Contact> search(@Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = "account")
    @Query("""
            SELECT c FROM Contact c
            WHERE c.account.id = :accountId
              AND (LOWER(c.firstName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.lastName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Contact> searchInAccount(@Param("accountId") Long accountId,
                                  @Param("search") String search,
                                  Pageable pageable);
}
