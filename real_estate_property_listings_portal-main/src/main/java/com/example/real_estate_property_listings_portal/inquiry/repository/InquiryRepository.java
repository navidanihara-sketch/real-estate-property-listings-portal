package com.example.real_estate_property_listings_portal.inquiry.repository;
import com.example.real_estate_property_listings_portal.inquiry.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository; // spring data repository interface
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface InquiryRepository extends JpaRepository<Inquiry, Long>{
    List<Inquiry> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);

    @Query(value = """
        SELECT i.*
        FROM inquiries i
        JOIN properties p ON i.property_id = p.property_id
        JOIN agents a ON p.agent_id = a.agent_id
        WHERE a.user_id = :agentUserId
        ORDER BY i.created_at DESC
        """, nativeQuery = true)
    List<Inquiry> findByAgentUserId(
            @Param("agentUserId") Long agentUserId
    );
}


//JpaRepository already provides common database methods

//save(inquiry), findByID(id), findAll(), existsById(id), deleteById(id)