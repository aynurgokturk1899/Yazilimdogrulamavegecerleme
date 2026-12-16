CREATE TABLE IF NOT EXISTS patient_connection (
    patient_id BIGINT NOT NULL REFERENCES users(id),
    clinician_id BIGINT NOT NULL REFERENCES users(id),
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (patient_id, clinician_id)
);
