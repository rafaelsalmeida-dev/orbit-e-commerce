INSERT INTO user_roles_tb (user_id, role_id)
SELECT
    'a12b34cd-1234-4567-8901-123456789abc',
    id
FROM roles_tb
WHERE name = 'ADMIN';