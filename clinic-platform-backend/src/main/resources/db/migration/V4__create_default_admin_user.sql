-- V4__create_default_admin_user.sql
-- Create default admin user for initial system access
-- Username: admin
-- Password: Admin@123 (BCrypt hashed)

INSERT INTO users (
    id,
    username,
    password_hash,
    email,
    phone,
    status,
    language,
    timezone,
    failed_login_count,
    created_at
) VALUES (
    gen_random_uuid(),
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- Admin@123
    'admin@clinic.com',
    '+84123456789',
    'ACTIVE',
    'vi',
    'Asia/Ho_Chi_Minh',
    0,
    CURRENT_TIMESTAMP
);

-- Assign SUPER_ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
CROSS JOIN roles r
WHERE u.username = 'admin'
AND r.name = 'SUPER_ADMIN';

-- Add comment
COMMENT ON TABLE users IS 'Default admin user created with username: admin, password: Admin@123';
