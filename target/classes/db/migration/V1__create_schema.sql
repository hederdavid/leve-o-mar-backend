CREATE TABLE users (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    cpf VARCHAR(20),
    avatar_url VARCHAR(500),
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE user_addresses (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    label VARCHAR(100) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    cep VARCHAR(15) NOT NULL,
    street VARCHAR(200) NOT NULL,
    number VARCHAR(30) NOT NULL,
    complement VARCHAR(120),
    neighborhood VARCHAR(120) NOT NULL,
    city VARCHAR(120) NOT NULL,
    state VARCHAR(10) NOT NULL
);

CREATE INDEX idx_user_addresses_user ON user_addresses(user_id);

CREATE TABLE user_badges (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(64) NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(40) NOT NULL,
    unlocked_at VARCHAR(30) NOT NULL,
    CONSTRAINT uq_user_badge UNIQUE (user_id, code)
);

CREATE INDEX idx_user_badges_user ON user_badges(user_id);

CREATE TABLE beaches (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(150) NOT NULL UNIQUE,
    city VARCHAR(120) NOT NULL,
    state VARCHAR(80) NOT NULL,
    uf VARCHAR(4) NOT NULL,
    region VARCHAR(40) NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    water_type VARCHAR(80) NOT NULL,
    headline VARCHAR(300) NOT NULL,
    description TEXT NOT NULL,
    history TEXT NOT NULL,
    curiosities_json TEXT NOT NULL DEFAULT '[]',
    cover_image VARCHAR(500) NOT NULL,
    gallery_images_json TEXT NOT NULL DEFAULT '[]',
    water_color VARCHAR(150) NOT NULL,
    sand_texture VARCHAR(200) NOT NULL,
    aroma_profile_json TEXT NOT NULL DEFAULT '[]',
    temperature_avg VARCHAR(30) NOT NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE products (
    id VARCHAR(64) PRIMARY KEY,
    beach_id VARCHAR(64) NOT NULL REFERENCES beaches(id),
    product_type VARCHAR(20) NOT NULL DEFAULT 'BOTTLE',
    beach_name VARCHAR(150) NOT NULL,
    city VARCHAR(120) NOT NULL,
    state VARCHAR(80) NOT NULL,
    uf VARCHAR(4) NOT NULL,
    region VARCHAR(40) NOT NULL,
    water_type VARCHAR(80) NOT NULL,
    category_tag VARCHAR(100) NOT NULL,
    highlight_tag VARCHAR(120) NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    tagline VARCHAR(350) NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    original_price NUMERIC(10, 2),
    volume VARCHAR(20) NOT NULL,
    glass_finish VARCHAR(100) NOT NULL,
    edition_number VARCHAR(40) NOT NULL,
    total_batch_quantity INTEGER NOT NULL,
    stock INTEGER NOT NULL,
    rating NUMERIC(3, 2) NOT NULL DEFAULT 5.00,
    review_count INTEGER NOT NULL DEFAULT 0,
    is_limited_edition BOOLEAN NOT NULL DEFAULT FALSE,
    is_best_seller BOOLEAN NOT NULL DEFAULT FALSE,
    is_new_release BOOLEAN NOT NULL DEFAULT FALSE,
    sensory_top VARCHAR(250) NOT NULL,
    sensory_heart VARCHAR(250) NOT NULL,
    sensory_base VARCHAR(250) NOT NULL,
    sand_origin VARCHAR(200) NOT NULL,
    sand_color VARCHAR(200) NOT NULL,
    sand_granulometry VARCHAR(150) NOT NULL,
    sand_collection_date VARCHAR(80) NOT NULL,
    story TEXT NOT NULL,
    bottle_image VARCHAR(500) NOT NULL,
    img_primary VARCHAR(500) NOT NULL,
    img_secondary VARCHAR(500) NOT NULL,
    img_sensory VARCHAR(500) NOT NULL,
    img_label_closeup VARCHAR(500) NOT NULL,
    model_3d_url VARCHAR(500),
    height_cm DOUBLE PRECISION NOT NULL,
    diameter_cm DOUBLE PRECISION NOT NULL,
    weight_grams INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_region ON products(region);
CREATE INDEX idx_products_type ON products(product_type);
CREATE INDEX idx_products_beach ON products(beach_id);

CREATE TABLE reviews (
    id VARCHAR(64) PRIMARY KEY,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    user_id VARCHAR(64) REFERENCES users(id) ON DELETE SET NULL,
    author VARCHAR(150) NOT NULL,
    city VARCHAR(120) NOT NULL,
    uf VARCHAR(4) NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    title VARCHAR(200),
    comment TEXT NOT NULL,
    is_verified_purchase BOOLEAN NOT NULL DEFAULT FALSE,
    likes_count INTEGER NOT NULL DEFAULT 0,
    created_at VARCHAR(80) NOT NULL,
    created_timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reviews_product ON reviews(product_id);

CREATE TABLE wishlist_items (
    id VARCHAR(64) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    added_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_wishlist_user_product UNIQUE (user_id, product_id)
);

CREATE TABLE coupons (
    id VARCHAR(64) PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(200) NOT NULL,
    discount_percent NUMERIC(5, 2) NOT NULL,
    min_order_value NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    max_uses INTEGER,
    used_count INTEGER NOT NULL DEFAULT 0,
    expires_at TIMESTAMPTZ,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders (
    id VARCHAR(64) PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    tracking_code VARCHAR(50) NOT NULL UNIQUE,
    user_id VARCHAR(64) REFERENCES users(id) ON DELETE SET NULL,
    customer_name VARCHAR(150) NOT NULL,
    customer_email VARCHAR(180) NOT NULL,
    customer_phone VARCHAR(30) NOT NULL,
    customer_cpf VARCHAR(20) NOT NULL,
    ship_cep VARCHAR(15) NOT NULL,
    ship_street VARCHAR(200) NOT NULL,
    ship_number VARCHAR(30) NOT NULL,
    ship_complement VARCHAR(120),
    ship_neighborhood VARCHAR(120) NOT NULL,
    ship_city VARCHAR(120) NOT NULL,
    ship_state VARCHAR(10) NOT NULL,
    shipping_option_id VARCHAR(64) NOT NULL,
    shipping_option_name VARCHAR(160) NOT NULL,
    shipping_carrier VARCHAR(160) NOT NULL,
    shipping_estimated_days INTEGER NOT NULL,
    shipping_fragile_protected BOOLEAN NOT NULL DEFAULT TRUE,
    payment_method VARCHAR(30) NOT NULL,
    subtotal NUMERIC(10, 2) NOT NULL,
    shipping_total NUMERIC(10, 2) NOT NULL,
    coupon_code VARCHAR(40),
    coupon_discount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    pix_discount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    discount NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    total NUMERIC(10, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    qr_code_pix TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    estimated_delivery_date TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_orders_created ON orders(created_at DESC);

CREATE TABLE order_items (
    id VARCHAR(64) PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id VARCHAR(64) NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL,
    is_bundle_item BOOLEAN NOT NULL DEFAULT FALSE,
    gift_message TEXT,
    recipient_name VARCHAR(150),
    dedication_text TEXT,
    include_collector_certificate BOOLEAN NOT NULL DEFAULT TRUE,
    glass_type VARCHAR(100),
    font_style VARCHAR(30),
    cork_type VARCHAR(120),
    wax_seal_color VARCHAR(40),
    added_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_items_order ON order_items(order_id);

CREATE TABLE order_payments (
    id VARCHAR(64) PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
    method VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    card_brand VARCHAR(40),
    card_last4 VARCHAR(4),
    installments INTEGER,
    auth_protocol VARCHAR(80),
    integrity_hash VARCHAR(128),
    pix_code TEXT,
    boleto_barcode VARCHAR(120),
    simulated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE order_tracking_events (
    id VARCHAR(64) PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL,
    phase VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(180) NOT NULL,
    lat DOUBLE PRECISION,
    lng DOUBLE PRECISION,
    event_timestamp VARCHAR(80) NOT NULL,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    is_current BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_tracking_events_order ON order_tracking_events(order_id, step_order);

CREATE TABLE bottle_certificates (
    id VARCHAR(64) PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    certificate_number VARCHAR(80) NOT NULL UNIQUE,
    beach_name VARCHAR(150) NOT NULL,
    state VARCHAR(80) NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    collection_date VARCHAR(80) NOT NULL,
    batch_number VARCHAR(80) NOT NULL,
    water_tone VARCHAR(120) NOT NULL,
    tide_condition VARCHAR(120) NOT NULL,
    dedication_text TEXT,
    curator_signature VARCHAR(200) NOT NULL
);

CREATE INDEX idx_certificates_order ON bottle_certificates(order_id);

CREATE TABLE newsletter_subscribers (
    id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(180) NOT NULL UNIQUE,
    subscribed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
