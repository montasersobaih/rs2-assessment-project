INSERT INTO account (id, username, password, activated, role, created_at)
VALUES
    ('96b6bd32-0d64-4dcb-abff-a9560741f63a', 'superadmin',      '$2y$10$Rr84qWDgQhwagE/PV7PwUeUQFYQao.v.0aW.jgXVWi0/PL5FN8Hje', true, 'SUPER_ADMIN', NOW())
    ON CONFLICT DO NOTHING;