-- V3__seed_initial_roles_and_permissions.sql
-- Seed default roles and permissions

-- Insert default roles
INSERT INTO roles (id, name, description) VALUES
    (gen_random_uuid(), 'SUPER_ADMIN', 'Super administrator with full system access'),
    (gen_random_uuid(), 'ADMIN', 'Clinic administrator'),
    (gen_random_uuid(), 'DOCTOR', 'Medical doctor'),
    (gen_random_uuid(), 'NURSE', 'Nurse'),
    (gen_random_uuid(), 'RECEPTIONIST', 'Receptionist'),
    (gen_random_uuid(), 'USER', 'Regular user/patient');

-- Insert auth module permissions
INSERT INTO permissions (id, code, description, module, scope) VALUES
    -- User management
    (gen_random_uuid(), 'user.view', 'View user details', 'user', 'CLINIC'),
    (gen_random_uuid(), 'user.create', 'Create new user', 'user', 'CLINIC'),
    (gen_random_uuid(), 'user.update', 'Update user information', 'user', 'CLINIC'),
    (gen_random_uuid(), 'user.delete', 'Delete user', 'user', 'CLINIC'),
    (gen_random_uuid(), 'user.manage_roles', 'Manage user roles', 'user', 'CLINIC'),

    -- Role management
    (gen_random_uuid(), 'role.view', 'View roles', 'role', 'GLOBAL'),
    (gen_random_uuid(), 'role.create', 'Create new role', 'role', 'GLOBAL'),
    (gen_random_uuid(), 'role.update', 'Update role', 'role', 'GLOBAL'),
    (gen_random_uuid(), 'role.delete', 'Delete role', 'role', 'GLOBAL'),
    (gen_random_uuid(), 'role.manage_permissions', 'Manage role permissions', 'role', 'GLOBAL'),

    -- Permission management
    (gen_random_uuid(), 'permission.view', 'View permissions', 'permission', 'GLOBAL'),
    (gen_random_uuid(), 'permission.create', 'Create new permission', 'permission', 'GLOBAL'),
    (gen_random_uuid(), 'permission.update', 'Update permission', 'permission', 'GLOBAL'),
    (gen_random_uuid(), 'permission.delete', 'Delete permission', 'permission', 'GLOBAL');

-- Assign all permissions to SUPER_ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'SUPER_ADMIN';

-- Assign user management permissions to ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN'
AND p.code IN ('user.view', 'user.create', 'user.update', 'user.manage_roles');

-- No permissions for regular USER role (will be handled by application logic)
