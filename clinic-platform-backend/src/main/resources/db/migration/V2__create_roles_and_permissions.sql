-- V2__create_roles_and_permissions.sql
-- Create roles and permissions tables for RBAC

-- Create roles table
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    deleted_at TIMESTAMP
);

-- Create permissions table
CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(100),
    description VARCHAR(255),
    module VARCHAR(50) NOT NULL,
    scope VARCHAR(20) NOT NULL DEFAULT 'CLINIC',
    created_at TIMESTAMP DEFAULT NOW(),
    deleted_at TIMESTAMP
);

-- Create user_roles junction table (many-to-many)
CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Create role_permissions junction table (many-to-many)
CREATE TABLE role_permissions (
    role_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- Create user_permissions table (direct permission assignment with override)
CREATE TABLE user_permissions (
    user_id UUID NOT NULL,
    permission_id UUID NOT NULL,
    action VARCHAR(10) NOT NULL,
    granted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    granted_by UUID,
    expires_at TIMESTAMP,
    PRIMARY KEY (user_id, permission_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_role_name ON roles(name);
CREATE INDEX idx_permission_code ON permissions(code);
CREATE INDEX idx_permission_module ON permissions(module);
CREATE INDEX idx_user_permission ON user_permissions(user_id, permission_id);

-- Add comments
COMMENT ON TABLE roles IS 'User roles for RBAC';
COMMENT ON TABLE permissions IS 'System permissions';
COMMENT ON TABLE user_roles IS 'User-Role many-to-many relationship';
COMMENT ON TABLE role_permissions IS 'Role-Permission many-to-many relationship';
COMMENT ON TABLE user_permissions IS 'Direct user permission assignment (override role permissions)';
COMMENT ON COLUMN permissions.scope IS 'Permission scope: GLOBAL, CLINIC, DEPARTMENT, PERSONAL';
COMMENT ON COLUMN user_permissions.action IS 'ALLOW or DENY - overrides role permissions';
