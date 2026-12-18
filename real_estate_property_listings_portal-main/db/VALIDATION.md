# SQL validation

Executed schema.sql, seed.sql and verify.sql using PGlite (embedded PostgreSQL engine).

- PASS: Schema and seed execute successfully
- PASS: All six table counts match
- PASS: Inquiry joins return buyer, property, owner and optional agent
- PASS: Missing property foreign key rejected
- PASS: Duplicate favorite rejected
- PASS: Second agent profile rejected
- PASS: Case variant email rejected
- PASS: Duplicate email rejected
- PASS: Review without target rejected
- PASS: Review with both targets rejected
- PASS: Invalid rating rejected
- PASS: Viewing without time rejected
- PASS: General inquiry with viewing status rejected
- PASS: Negative price rejected
- PASS: Referenced property deletion blocked
- PASS: Generated IDs avoid seed records; inquiry insert/update/delete succeed
- PASS: Valid viewing approval succeeds

This is SQL-level validation, not a Spring Boot startup or JDBC integration test. Run the application locally after adding your credentials.
