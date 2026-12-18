package com.example.real_estate_property_listings_portal.agent.repository;

import com.example.real_estate_property_listings_portal.agent.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    boolean existsByUser_UserId(Long userId);

    Optional<Agent> findByUser_UserId(Long userId);

    @Query("""
            SELECT a
            FROM Agent a
            JOIN a.user u
            WHERE u.active = true
              AND a.experienceYears >= :minExperience
              AND (
                  :keyword = ''
                  OR LOCATE(:keyword, LOWER(u.name)) > 0
                  OR LOCATE(:keyword, LOWER(COALESCE(a.agencyName, ''))) > 0
                  OR LOCATE(:keyword, LOWER(COALESCE(a.address, ''))) > 0
              )
            """)
    Page<Agent> search(
            @Param("keyword") String keyword,
            @Param("minExperience") int minExperience,
            Pageable pageable
    );
}