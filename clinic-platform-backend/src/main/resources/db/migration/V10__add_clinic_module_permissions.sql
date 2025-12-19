-- V10: Add clinic module permissions
-- Clinic Management permissions
INSERT INTO permissions (id, code, name, module, scope, description, created_at) VALUES
    (gen_random_uuid(), 'CLINIC_CREATE', 'Create Clinic', 'CLINIC', 'GLOBAL', 'Create new clinics', NOW()),
    (gen_random_uuid(), 'CLINIC_VIEW', 'View Clinic', 'CLINIC', 'CLINIC', 'View clinic details', NOW()),
    (gen_random_uuid(), 'CLINIC_UPDATE', 'Update Clinic', 'CLINIC', 'CLINIC', 'Update clinic information', NOW()),
    (gen_random_uuid(), 'CLINIC_DELETE', 'Delete Clinic', 'CLINIC', 'GLOBAL', 'Delete clinics', NOW());

-- Department Management permissions
INSERT INTO permissions (id, code, name, module, scope, description, created_at) VALUES
    (gen_random_uuid(), 'DEPT_CREATE', 'Create Department', 'DEPARTMENT', 'CLINIC', 'Create new departments', NOW()),
    (gen_random_uuid(), 'DEPT_VIEW', 'View Department', 'DEPARTMENT', 'CLINIC', 'View department details', NOW()),
    (gen_random_uuid(), 'DEPT_UPDATE', 'Update Department', 'DEPARTMENT', 'CLINIC', 'Update department information', NOW()),
    (gen_random_uuid(), 'DEPT_DELETE', 'Delete Department', 'DEPARTMENT', 'CLINIC', 'Delete departments', NOW());

-- Room Management permissions
INSERT INTO permissions (id, code, name, module, scope, description, created_at) VALUES
    (gen_random_uuid(), 'ROOM_CREATE', 'Create Room', 'ROOM', 'CLINIC', 'Create new rooms', NOW()),
    (gen_random_uuid(), 'ROOM_VIEW', 'View Room', 'ROOM', 'CLINIC', 'View room details', NOW()),
    (gen_random_uuid(), 'ROOM_UPDATE', 'Update Room', 'ROOM', 'CLINIC', 'Update room information', NOW()),
    (gen_random_uuid(), 'ROOM_DELETE', 'Delete Room', 'ROOM', 'CLINIC', 'Delete rooms', NOW());

-- Staff Management permissions
INSERT INTO permissions (id, code, name, module, scope, description, created_at) VALUES
    (gen_random_uuid(), 'STAFF_CREATE', 'Create Staff', 'STAFF', 'CLINIC', 'Create staff assignments', NOW()),
    (gen_random_uuid(), 'STAFF_VIEW', 'View Staff', 'STAFF', 'CLINIC', 'View staff details', NOW()),
    (gen_random_uuid(), 'STAFF_UPDATE', 'Update Staff', 'STAFF', 'CLINIC', 'Update staff information', NOW()),
    (gen_random_uuid(), 'STAFF_DELETE', 'Delete Staff', 'STAFF', 'CLINIC', 'Delete staff assignments', NOW());

-- Work Shift Management permissions
INSERT INTO permissions (id, code, name, module, scope, description, created_at) VALUES
    (gen_random_uuid(), 'SHIFT_CREATE', 'Create Work Shift', 'WORK_SHIFT', 'CLINIC', 'Create work shifts', NOW()),
    (gen_random_uuid(), 'SHIFT_VIEW', 'View Work Shift', 'WORK_SHIFT', 'CLINIC', 'View work shift details', NOW()),
    (gen_random_uuid(), 'SHIFT_UPDATE', 'Update Work Shift', 'WORK_SHIFT', 'CLINIC', 'Update work shift information', NOW()),
    (gen_random_uuid(), 'SHIFT_DELETE', 'Delete Work Shift', 'WORK_SHIFT', 'CLINIC', 'Delete work shifts', NOW());

-- Assign clinic management permissions to SUPER_ADMIN role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'SUPER_ADMIN'
AND p.code IN (
    'CLINIC_CREATE', 'CLINIC_VIEW', 'CLINIC_UPDATE', 'CLINIC_DELETE',
    'DEPT_CREATE', 'DEPT_VIEW', 'DEPT_UPDATE', 'DEPT_DELETE',
    'ROOM_CREATE', 'ROOM_VIEW', 'ROOM_UPDATE', 'ROOM_DELETE',
    'STAFF_CREATE', 'STAFF_VIEW', 'STAFF_UPDATE', 'STAFF_DELETE',
    'SHIFT_CREATE', 'SHIFT_VIEW', 'SHIFT_UPDATE', 'SHIFT_DELETE'
);

-- Assign clinic management permissions to ADMIN role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN'
AND p.code IN (
    'CLINIC_VIEW', 'CLINIC_UPDATE',
    'DEPT_CREATE', 'DEPT_VIEW', 'DEPT_UPDATE', 'DEPT_DELETE',
    'ROOM_CREATE', 'ROOM_VIEW', 'ROOM_UPDATE', 'ROOM_DELETE',
    'STAFF_CREATE', 'STAFF_VIEW', 'STAFF_UPDATE',
    'SHIFT_CREATE', 'SHIFT_VIEW', 'SHIFT_UPDATE', 'SHIFT_DELETE'
);

-- Assign view permissions to DOCTOR and NURSE roles
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name IN ('DOCTOR', 'NURSE')
AND p.code IN (
    'CLINIC_VIEW', 'DEPT_VIEW', 'ROOM_VIEW', 'STAFF_VIEW', 'SHIFT_VIEW'
);

-- Assign receptionist permissions
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'RECEPTIONIST'
AND p.code IN (
    'CLINIC_VIEW', 'DEPT_VIEW', 'ROOM_VIEW', 'STAFF_VIEW', 'SHIFT_VIEW'
);
