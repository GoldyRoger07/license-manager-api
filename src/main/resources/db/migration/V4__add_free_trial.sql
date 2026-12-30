ALTER TABLE plans
    ADD COLUMN trial_days INT NOT NULL DEFAULT 0;

ALTER TABLE subscriptions
    MODIFY COLUMN status ENUM('PENDING_PAYMENT', 'TRIALING', 'ACTIVE', 'PAST_DUE', 'CANCELED', 'EXPIRED') NOT NULL DEFAULT 'PENDING_PAYMENT',
    ADD COLUMN is_trial BOOLEAN NOT NULL DEFAULT FALSE;

-- Suivi anti-abus : empêche une même entreprise ou une même machine de cumuler les essais gratuits
CREATE TABLE product_trials_used (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    machine_fingerprint VARCHAR(128) NULL,
    used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_trial_user_prod (product_id, user_id),
    UNIQUE KEY uk_trial_hwid_prod (product_id, machine_fingerprint),
    CONSTRAINT fk_trial_prod FOREIGN KEY (product_id) REFERENCES products(id)
);
