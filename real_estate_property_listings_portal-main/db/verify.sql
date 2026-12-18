-- Read-only check: run after schema.sql and seed.sql.
SELECT 'users' AS table_name, count(*) AS row_count FROM public.users
UNION ALL SELECT 'agents', count(*) FROM public.agents
UNION ALL SELECT 'properties', count(*) FROM public.properties
UNION ALL SELECT 'inquiries', count(*) FROM public.inquiries
UNION ALL SELECT 'favorites', count(*) FROM public.favorites
UNION ALL SELECT 'reviews', count(*) FROM public.reviews;

SELECT i.inquiry_id, u.name AS buyer, p.title AS property,
       owner.name AS owner, a.agency_name AS assigned_agency,
       i.inquiry_type, i.status
FROM public.inquiries i
JOIN public.users u ON u.user_id = i.buyer_id
JOIN public.properties p ON p.property_id = i.property_id
JOIN public.users owner ON owner.user_id = p.owner_id
LEFT JOIN public.agents a ON a.agent_id = p.agent_id
ORDER BY i.inquiry_id;
