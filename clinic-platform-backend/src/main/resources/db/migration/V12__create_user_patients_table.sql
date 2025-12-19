-- V12: Create user_patients junction table
CREATE TABLE user_patients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    relation_type VARCHAR(20) NOT NULL,
    linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_patient_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_patient_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
    CONSTRAINT uk_user_patient UNIQUE (user_id, patient_id)
);

-- Indexes for user_patients table
CREATE INDEX idx_user_patient_user ON user_patients(user_id);
CREATE INDEX idx_user_patient_patient ON user_patients(patient_id);

-- Comments
COMMENT ON TABLE user_patients IS 'Many-to-many relationship between users and patients';
COMMENT ON COLUMN user_patients.relation_type IS 'Type of relationship: SELF, PARENT, CHILD, SPOUSE, GUARDIAN, OTHER';
