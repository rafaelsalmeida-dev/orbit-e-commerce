INSERT INTO users_tb (
    id,
    email,
    password,
    name,
    account_non_expired,
    account_non_locked,
    credentials_non_expired,
    enabled
)
VALUES (
    'a12b34cd-1234-4567-8901-123456789abc',
    'admin@orbit.com',
    '{pbkdf2}f17e1068442f302c3ea65cc2c4d33cd833052a5cb1db394c0908542151bcb50475a9ececbf3716be12a5e16eab053956',
    'Orbit Administrator',
    TRUE,
    TRUE,
    TRUE,
    TRUE
);