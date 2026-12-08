-- Vykdo administratorius, pasirinkęs kursinis_mkam bazę.
-- Lentelės nekuriamos iš naujo ir duomenys nešalinami.
-- Programa lentelių nekuria (hbm2ddl=validate), todėl schema turi sutapti su modeliu.

CREATE TABLE IF NOT EXISTS app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(80) NOT NULL,
    surname VARCHAR(80) NOT NULL,
    email VARCHAR(120),
    phone_number VARCHAR(30),
    is_blocked BIT(1) NOT NULL,
    date_created DATETIME(6) NOT NULL,
    date_modified DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    street VARCHAR(120) NOT NULL,
    city VARCHAR(80) NOT NULL,
    postal_code VARCHAR(20),
    country VARCHAR(80) NOT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(120) NOT NULL,
    company_code VARCHAR(30) NOT NULL,
    description VARCHAR(2000),
    web_site VARCHAR(200),
    phone_number VARCHAR(30),
    address_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_company_code UNIQUE (company_code),
    CONSTRAINT fk_companies_address FOREIGN KEY (address_id) REFERENCES addresses(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS clients (
    id BIGINT NOT NULL,
    city VARCHAR(80),
    latitude DOUBLE,
    longitude DOUBLE,
    PRIMARY KEY (id),
    CONSTRAINT fk_clients_base FOREIGN KEY (id) REFERENCES app_users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    position_name VARCHAR(80),
    specialization VARCHAR(120),
    PRIMARY KEY (id),
    CONSTRAINT fk_employees_base FOREIGN KEY (id) REFERENCES app_users(id),
    CONSTRAINT fk_employees_company FOREIGN KEY (company_id) REFERENCES companies(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS managers (
    id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_managers_base FOREIGN KEY (id) REFERENCES app_users(id),
    CONSTRAINT fk_managers_company FOREIGN KEY (company_id) REFERENCES companies(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS admins (
    id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_admins_base FOREIGN KEY (id) REFERENCES app_users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS pets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    pet_name VARCHAR(80) NOT NULL,
    species VARCHAR(20) NOT NULL,
    pet_size VARCHAR(20) NOT NULL,
    breed VARCHAR(80),
    birthday DATE,
    PRIMARY KEY (id),
    CONSTRAINT fk_pets_owner FOREIGN KEY (owner_id) REFERENCES clients(id),
    CONSTRAINT ck_pet_species CHECK (species IN ('DOG','CAT','RABBIT','BIRD','RODENT','OTHER')),
    CONSTRAINT ck_pet_size CHECK (pet_size IN ('SMALL','MEDIUM','LARGE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    service_name VARCHAR(120) NOT NULL,
    description VARCHAR(2000),
    service_type VARCHAR(20) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    duration_minutes INT NOT NULL,
    service_location VARCHAR(20) NOT NULL,
    is_active BIT(1) NOT NULL,
    is_unavailable BIT(1) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_services_company FOREIGN KEY (company_id) REFERENCES companies(id),
    CONSTRAINT ck_service_price CHECK (price >= 0),
    CONSTRAINT ck_service_duration CHECK (duration_minutes > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS service_species (
    service_id BIGINT NOT NULL,
    species VARCHAR(20) NOT NULL,
    PRIMARY KEY (service_id, species),
    CONSTRAINT fk_service_species FOREIGN KEY (service_id) REFERENCES services(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS service_sizes (
    service_id BIGINT NOT NULL,
    pet_size VARCHAR(20) NOT NULL,
    PRIMARY KEY (service_id, pet_size),
    CONSTRAINT fk_service_sizes FOREIGN KEY (service_id) REFERENCES services(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS service_caretakers (
    service_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    PRIMARY KEY (service_id, employee_id),
    CONSTRAINT fk_caretakers_service FOREIGN KEY (service_id) REFERENCES services(id),
    CONSTRAINT fk_caretakers_employee FOREIGN KEY (employee_id) REFERENCES employees(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS working_hours (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    break_start TIME,
    break_end TIME,
    max_pets INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_working_day UNIQUE (employee_id, day_of_week),
    CONSTRAINT fk_working_hours_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT ck_working_time CHECK (end_time > start_time),
    CONSTRAINT ck_max_pets CHECK (max_pets > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS time_off (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_id BIGINT NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    time_off_type VARCHAR(20) NOT NULL,
    reason VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_time_off_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT ck_time_off_period CHECK (end_time > start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    pet_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes VARCHAR(2000),
    date_created DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_reservations_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_reservations_pet FOREIGN KEY (pet_id) REFERENCES pets(id),
    CONSTRAINT fk_reservations_service FOREIGN KEY (service_id) REFERENCES services(id),
    CONSTRAINT fk_reservations_employee FOREIGN KEY (employee_id) REFERENCES employees(id),
    CONSTRAINT ck_reservation_time CHECK (end_time > start_time),
    CONSTRAINT ck_reservation_status CHECK (status IN ('PENDING','CONFIRMED','IN_PROGRESS','COMPLETED','CANCELLED','REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    recipient_id BIGINT,
    message_text VARCHAR(4000) NOT NULL,
    sent_at DATETIME(6) NOT NULL,
    read_at DATETIME(6),
    is_edited BIT(1) NOT NULL,
    edited_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_messages_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES app_users(id),
    CONSTRAINT fk_messages_recipient FOREIGN KEY (recipient_id) REFERENCES app_users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS service_reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    actual_start DATETIME(6),
    actual_end DATETIME(6),
    description VARCHAR(4000),
    walked_km DECIMAL(6,2),
    is_fed BIT(1) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_report_reservation UNIQUE (reservation_id),
    CONSTRAINT fk_reports_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT ck_walked_km CHECK (walked_km IS NULL OR walked_km >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS report_photos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_id BIGINT NOT NULL,
    file_name VARCHAR(200) NOT NULL,
    photo_data MEDIUMBLOB NOT NULL,
    uploaded_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_photos_report FOREIGN KEY (report_id) REFERENCES service_reports(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS incidents (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    reported_by BIGINT NOT NULL,
    description VARCHAR(4000) NOT NULL,
    incident_status VARCHAR(20) NOT NULL,
    date_created DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_incidents_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_incidents_user FOREIGN KEY (reported_by) REFERENCES app_users(id),
    CONSTRAINT ck_incident_status CHECK (incident_status IN ('ONGOING','CLEARED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    rating INT NOT NULL,
    pet_behaviour_rating INT,
    review_comment VARCHAR(2000),
    is_active BIT(1) NOT NULL,
    date_created DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_review_author UNIQUE (reservation_id, author_id),
    CONSTRAINT fk_reviews_reservation FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    CONSTRAINT fk_reviews_author FOREIGN KEY (author_id) REFERENCES app_users(id),
    CONSTRAINT ck_review_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT ck_pet_rating CHECK (pet_behaviour_rating IS NULL OR pet_behaviour_rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS comments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    parent_id BIGINT,
    comment_text VARCHAR(2000) NOT NULL,
    date_created DATETIME(6) NOT NULL,
    is_edited BIT(1) NOT NULL,
    is_removed BIT(1) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_comments_company FOREIGN KEY (company_id) REFERENCES companies(id),
    CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES app_users(id),
    CONSTRAINT fk_comments_parent FOREIGN KEY (parent_id) REFERENCES comments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
