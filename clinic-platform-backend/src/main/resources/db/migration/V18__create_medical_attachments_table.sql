-- Migration: Create medical_attachments table
-- Stores file attachments (images, PDFs, DICOM) for medical records

CREATE TABLE medical_attachments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    medical_record_id UUID NOT NULL,
    
    -- File details
    file_type VARCHAR(20) NOT NULL,
    file_url TEXT NOT NULL,
    file_name VARCHAR(255),
    file_size BIGINT,
    description TEXT,
    
    -- Audit fields
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    deleted_at TIMESTAMP,
    deleted_by UUID,
    
    CONSTRAINT fk_medical_attachments_record FOREIGN KEY (medical_record_id) REFERENCES medical_records(id),
    CONSTRAINT chk_medical_attachments_file_type CHECK (file_type IN ('IMAGE', 'PDF', 'DICOM'))
);

-- Indexes
CREATE INDEX idx_medical_attachments_record_id ON medical_attachments(medical_record_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_medical_attachments_file_type ON medical_attachments(file_type) WHERE deleted_at IS NULL;

-- Comments
COMMENT ON TABLE medical_attachments IS 'File attachments for medical records (images, PDFs, DICOM files)';
COMMENT ON COLUMN medical_attachments.file_type IS 'Allowed values: IMAGE, PDF, DICOM';
