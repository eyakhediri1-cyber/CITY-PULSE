CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    icon VARCHAR(255),
    CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE TABLE activities (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(4000),
    location VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    price NUMERIC(19,2) DEFAULT 0,
    capacity INTEGER NOT NULL,
    available_places INTEGER NOT NULL,
    image_url VARCHAR(255),
    category_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activities_category FOREIGN KEY (category_id)
        REFERENCES categories(id),
    CONSTRAINT ck_activities_capacity CHECK (capacity > 0),
    CONSTRAINT ck_activities_available_places CHECK (available_places >= 0),
    CONSTRAINT ck_activities_dates CHECK (end_date >= start_date)
);

CREATE TABLE reservations (
    id BIGSERIAL PRIMARY KEY,
    reservation_reference VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    number_of_places INTEGER NOT NULL,
    total_price NUMERIC(19,2),
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    reservation_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reservations_reference UNIQUE (reservation_reference),
    CONSTRAINT fk_reservations_user FOREIGN KEY (user_id)
        REFERENCES users(id),
    CONSTRAINT fk_reservations_activity FOREIGN KEY (activity_id)
        REFERENCES activities(id),
    CONSTRAINT ck_reservations_places CHECK (number_of_places >= 1),
    CONSTRAINT ck_reservations_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))
);

CREATE INDEX idx_activities_category_id ON activities(category_id);
CREATE INDEX idx_activities_location ON activities(location);
CREATE INDEX idx_reservations_user_id ON reservations(user_id);
CREATE INDEX idx_reservations_activity_id ON reservations(activity_id);
CREATE INDEX idx_reservations_status ON reservations(status);
