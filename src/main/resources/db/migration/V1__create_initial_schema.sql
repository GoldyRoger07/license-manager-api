
-- ==========================================
-- 1. ADMINISTRATION
-- ==========================================

CREATE TABLE admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE admin_user_roles (
    admin_user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,

    PRIMARY KEY (admin_user_id, role_id),

    CONSTRAINT fk_admin_role_user
        FOREIGN KEY (admin_user_id)
        REFERENCES admin_users(id),

    CONSTRAINT fk_admin_role_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
);

-- ==========================================
-- 2. CLIENTS
-- ==========================================

CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(180) NOT NULL,
    email VARCHAR(180),
    phone VARCHAR(30),
    address VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_customers_email ON customers(email);

-- ==========================================
-- 3. PRODUITS
-- ==========================================

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- 4. FORMULES D'ABONNEMENT
-- ==========================================

CREATE TABLE plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    duration_days INT NOT NULL,
    max_devices INT NOT NULL,
    grace_days INT NOT NULL DEFAULT 7,
    price DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    active BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_plan_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT uk_plan_product_code
        UNIQUE (product_id, code),

    CONSTRAINT chk_plan_duration
        CHECK (duration_days > 0),

    CONSTRAINT chk_plan_devices
        CHECK (max_devices > 0),

    CONSTRAINT chk_plan_price
        CHECK (price >= 0)
);

-- ==========================================
-- 5. ABONNEMENTS
-- ==========================================

CREATE TABLE subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    starts_at TIMESTAMP NULL,
    expires_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_subscription_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT fk_subscription_product
        FOREIGN KEY (product_id)
        REFERENCES products(id),

    CONSTRAINT fk_subscription_plan
        FOREIGN KEY (plan_id)
        REFERENCES plans(id)
);

CREATE INDEX idx_subscription_customer
    ON subscriptions(customer_id);

CREATE INDEX idx_subscription_status
    ON subscriptions(status);

-- ==========================================
-- 6. LICENCES
-- ==========================================

CREATE TABLE licenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscription_id BIGINT NOT NULL UNIQUE,

    license_key_hash VARCHAR(255) NOT NULL UNIQUE,
    key_prefix VARCHAR(30) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    revoked_at TIMESTAMP NULL,

    CONSTRAINT fk_license_subscription
        FOREIGN KEY (subscription_id)
        REFERENCES subscriptions(id)
);

-- ==========================================
-- 7. APPAREILS
-- ==========================================

CREATE TABLE devices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    license_id BIGINT NOT NULL,

    device_fingerprint_hash VARCHAR(255) NOT NULL,
    device_name VARCHAR(150),

    activated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP NULL,
    deactivated_at TIMESTAMP NULL,

    CONSTRAINT fk_device_license
        FOREIGN KEY (license_id)
        REFERENCES licenses(id),

    CONSTRAINT uk_license_device
        UNIQUE (license_id, device_fingerprint_hash)
);

CREATE INDEX idx_devices_license
    ON devices(license_id);

-- ==========================================
-- 8. PAIEMENTS
-- ==========================================

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscription_id BIGINT NOT NULL,

    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',

    payment_method VARCHAR(30) NOT NULL,
    reference VARCHAR(150) UNIQUE,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    created_by BIGINT NULL,
    paid_at TIMESTAMP NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_subscription
        FOREIGN KEY (subscription_id)
        REFERENCES subscriptions(id),

    CONSTRAINT fk_payment_admin
        FOREIGN KEY (created_by)
        REFERENCES admin_users(id),

    CONSTRAINT chk_payment_amount
        CHECK (amount >= 0)
);

CREATE INDEX idx_payment_subscription
    ON payments(subscription_id);

CREATE INDEX idx_payment_status
    ON payments(status);
