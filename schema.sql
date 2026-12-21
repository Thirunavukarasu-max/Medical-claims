CREATE DATABASE IF NOT EXISTS claims_portal;
USE claims_portal;

CREATE TABLE IF NOT EXISTS claims (
    claim_id BIGINT NOT NULL AUTO_INCREMENT,
    patient_id VARCHAR(64) NOT NULL,
    policy_number VARCHAR(64) NOT NULL,
    claim_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    PRIMARY KEY (claim_id)
);
