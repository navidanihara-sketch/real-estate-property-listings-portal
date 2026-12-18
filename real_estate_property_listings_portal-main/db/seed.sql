-- Fictional local development records. Run ONCE after schema.sql, before app use.
-- These accounts cannot log in: password_hash contains a non-login marker.
-- User Management must register real test accounts with securely encoded passwords.
-- No seeded ADMIN account or shared password is created.
BEGIN;
INSERT INTO public.users (user_id,name,email,password_hash,phone) VALUES
(1,'Demo Buyer','buyer@example.test','!NO_LOGIN_SEED_ACCOUNT',NULL),
(2,'Demo Owner','owner@example.test','!NO_LOGIN_SEED_ACCOUNT',NULL),
(3,'Demo Agent','agent@example.test','!NO_LOGIN_SEED_ACCOUNT',NULL);

INSERT INTO public.agents (agent_id,user_id,agency_name,bio,experience_years)
VALUES (1,3,'Demo City Homes','Fictional development profile.',3);

INSERT INTO public.properties
(property_id,owner_id,agent_id,title,description,property_type,listing_type,location,price,bedrooms,bathrooms,area_sqft)
VALUES
(1,2,1,'Demo house in Colombo','Sample listing managed by an agent.','HOUSE','SALE','Colombo',35000000.00,3,2,2000.00),
(2,2,NULL,'Demo apartment in Kandy','Sample listing managed directly by its owner.','APARTMENT','RENT','Kandy',85000.00,2,1,900.00);

INSERT INTO public.inquiries
(inquiry_id,buyer_id,property_id,inquiry_type,message,requested_viewing_at)
VALUES
(1,1,1,'GENERAL','Is this property still available?',NULL),
(2,1,2,'VIEWING','May I view this apartment next week?',CURRENT_TIMESTAMP + INTERVAL '7 days');

INSERT INTO public.favorites (favorite_id,user_id,property_id,category,note)
VALUES (1,1,1,'HIGH_PRIORITY','Sample saved property.');

INSERT INTO public.reviews (review_id,user_id,property_id,agent_id,rating,comment)
VALUES (1,1,1,NULL,4,'Fictional property feedback for testing.'),
       (2,1,NULL,1,5,'Fictional agent feedback for testing.');
COMMIT;
