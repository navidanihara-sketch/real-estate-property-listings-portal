package com.example.real_estate_property_listings_portal.inquiry.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PropertyLookupRepository {
    private final JdbcTemplate jdbcTemplate;

    public PropertyLookupRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsById(Long propertyId) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM properties
                    WHERE property_id = ?
                )
                """;

        Boolean exists = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                propertyId
        );
        return Boolean.TRUE.equals(exists);
    }
    public boolean isAssignedAgent(Long propertyId, Long agentUserId) {
        String sql = """
            SELECT EXISTS (
                SELECT 1
                FROM properties p
                JOIN agents a ON p.agent_id = a.agent_id
                WHERE p.property_id = ?
                  AND a.user_id = ?
            )
            """;

        Boolean assigned = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                propertyId,
                agentUserId
        );

        return Boolean.TRUE.equals(assigned);
    }
}
