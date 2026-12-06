INSERT INTO account (id, username, password, activated, role, created_at)
VALUES ('96b6bd32-0d64-4dcb-abff-a9560741f63a', 'superadmin', '', true, 'SUPER_ADMIN', NOW()) ON CONFLICT DO NOTHING;