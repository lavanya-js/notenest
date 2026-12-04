-- V1: core schema for NoteNest

CREATE TABLE roles (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL,
    CONSTRAINT uq_roles_name UNIQUE (name)
);

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role_id       BIGINT NOT NULL,
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE departments (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uq_departments_name UNIQUE (name)
);

CREATE TABLE semesters (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    semester_number INT NOT NULL,
    name            VARCHAR(30) NOT NULL,
    CONSTRAINT uq_semesters_number UNIQUE (semester_number)
);

CREATE TABLE subjects (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    code          VARCHAR(20) NOT NULL,
    name          VARCHAR(150) NOT NULL,
    department_id BIGINT NOT NULL,
    semester_id   BIGINT NOT NULL,
    CONSTRAINT uq_subjects_code UNIQUE (code),
    CONSTRAINT fk_subjects_department FOREIGN KEY (department_id) REFERENCES departments (id),
    CONSTRAINT fk_subjects_semester FOREIGN KEY (semester_id) REFERENCES semesters (id)
);

CREATE TABLE notes (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(150) NOT NULL,
    description       VARCHAR(1000),
    topic             VARCHAR(150) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    stored_filename   VARCHAR(100) NOT NULL,
    file_size         BIGINT NOT NULL,
    file_type         VARCHAR(10) NOT NULL DEFAULT 'PDF',
    subject_id        BIGINT NOT NULL,
    uploaded_by       BIGINT NOT NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_notes_stored_filename UNIQUE (stored_filename),
    CONSTRAINT fk_notes_subject FOREIGN KEY (subject_id) REFERENCES subjects (id),
    CONSTRAINT fk_notes_user FOREIGN KEY (uploaded_by) REFERENCES users (id)
);
