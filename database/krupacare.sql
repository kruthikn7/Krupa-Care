-- =========================================================
-- KRUPA CARE - Diagnostic Lab Management System
-- Database Schema (v2)
-- =========================================================

CREATE DATABASE IF NOT EXISTS krupacare;
USE krupacare;

-- ---------------------------------------------------------
-- USERS  (staff / receptionist / admin login accounts)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name   VARCHAR(100) NOT NULL,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,       -- hashed password
    email       VARCHAR(100),
    role        VARCHAR(20)  DEFAULT 'STAFF', -- ADMIN / STAFF
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------
-- DOCTORS  ("Referring Doctors" master under Settings)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    specialization VARCHAR(100),
    phone          VARCHAR(20)
);

-- ---------------------------------------------------------
-- REF_CENTERS  ("Reference Centers" master under Settings)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS ref_centers (
    ref_center_id INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    phone         VARCHAR(20)
);

-- ---------------------------------------------------------
-- TESTS  ("Report Master" / "Lab Test Price Lists" under Settings)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS tests (
    test_id     INT AUTO_INCREMENT PRIMARY KEY,
    test_name   VARCHAR(100) NOT NULL,
    category    VARCHAR(50)  NOT NULL,   -- e.g. Haematology, Biochemistry, Radiology
    price       DOUBLE NOT NULL
);

-- ---------------------------------------------------------
-- PATIENTS
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS patients (
    patient_id   INT AUTO_INCREMENT PRIMARY KEY,
    patient_no   VARCHAR(20) UNIQUE,       -- auto-generated, e.g. 26070059
    initial      VARCHAR(10),              -- Mr / Mrs / Miss / Master / Baby
    name         VARCHAR(100) NOT NULL,
    age_years    INT DEFAULT 0,
    age_months   INT DEFAULT 0,
    age_days     INT DEFAULT 0,
    sex          VARCHAR(10) NOT NULL,     -- Male / Female / Other
    mobile       VARCHAR(20),
    email        VARCHAR(100),
    address      VARCHAR(255),
    doctor_id    INT,
    created_by   INT,                      -- user_id of staff who registered patient
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- ---------------------------------------------------------
-- PATIENT_TESTS  (which tests were ordered for a patient - visit record)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS patient_tests (
    pt_id        INT AUTO_INCREMENT PRIMARY KEY,
    patient_id   INT NOT NULL,
    bill_id      INT,                  -- which order/visit this test belongs to
    test_id      INT NOT NULL,
    test_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    result       VARCHAR(255),         -- free text result / value
    report_path  VARCHAR(255),         -- link/path to uploaded report file (optional)
    status       VARCHAR(20) DEFAULT 'PENDING',  -- PENDING / COMPLETED
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (test_id)    REFERENCES tests(test_id)
);

-- ---------------------------------------------------------
-- BILLS  (one bill = one "New Order" / lab visit)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS bills (
    bill_id              INT AUTO_INCREMENT PRIMARY KEY,
    lab_no               VARCHAR(30),
    patient_id           INT NOT NULL,
    doctor_id            INT,                  -- referred by, snapshot at order time
    ref_center_id        INT,
    registration_type    VARCHAR(30) DEFAULT 'OP',   -- OP / IP / Home Collection
    insurance_provider   VARCHAR(50),
    provisional_diagnosis VARCHAR(255),
    notes                VARCHAR(255),
    remark               VARCHAR(100),
    emergency_flag       TINYINT(1) DEFAULT 0,
    mlc_flag             TINYINT(1) DEFAULT 0,
    collection_type      VARCHAR(20) DEFAULT 'Office', -- Home / Office
    bill_date            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    order_date           DATE,
    total_amount         DOUBLE NOT NULL,
    amount_paid          DOUBLE DEFAULT 0,
    payment_mode         VARCHAR(20),          -- Cash / Card / UPI
    status               VARCHAR(20) DEFAULT 'PAID',  -- PAID / DUE
    printed              TINYINT(1) DEFAULT 0,
    created_by           INT,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id),
    FOREIGN KEY (ref_center_id) REFERENCES ref_centers(ref_center_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- ---------------------------------------------------------
-- BILL_ITEMS  (line items of a bill -> which tests were billed)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS bill_items (
    bill_item_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id      INT NOT NULL,
    test_id      INT NOT NULL,
    test_name    VARCHAR(100) NOT NULL,
    category     VARCHAR(50),
    price        DOUBLE NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id),
    FOREIGN KEY (test_id) REFERENCES tests(test_id)
);

-- ---------------------------------------------------------
-- SAMPLE DATA
-- ---------------------------------------------------------
INSERT INTO doctors (name, specialization, phone) VALUES
('Dr. Ramesh Rao', 'General Physician', '9900011122'),
('Dr. Sneha Iyer', 'Pathologist', '9900033344'),
('Dr. Arjun Nair', 'Cardiologist', '9900055566'),
('Dr. Shyamprasad', 'General Physician', '9900077788'),
('Dr. Indudhar', 'ENT Specialist', '9900099911');

INSERT INTO ref_centers (name, phone) VALUES
('Self / Walk-in', NULL),
('City Care Hospital', '9880011223'),
('Sunrise Multi-specialty Clinic', '9880044556');

INSERT INTO tests (test_name, category, price) VALUES
('Complete Blood Count Advanced (CBC Advanced)', 'Haematology', 400),
('Complete Haemogram', 'Haematology', 350),
('Hemoglobin (Hb)', 'Haematology', 120),
('ESR (Erythrocyte Sedimentation Rate)', 'Haematology', 100),
('Platelet Count', 'Haematology', 150),
('Absolute Eosinophil Count (AEC)', 'Haematology', 200),
('Blood Group and Rh Type', 'Haematology', 50),
('FBS (Fasting Blood Sugar)', 'Biochemistry', 100),
('PPBS (Post Prandial Blood Sugar)', 'Biochemistry', 100),
('RBS (Random Blood Sugar)', 'Biochemistry', 100),
('HbA1c (Glycated Hemoglobin)', 'Biochemistry', 500),
('Lipid Profile Test (LPT)', 'Biochemistry', 600),
('Total Cholesterol', 'Biochemistry', 200),
('Triglycerides (TGL)', 'Biochemistry', 200),
('Liver Function Test (LFT)', 'Biochemistry', 700),
('Kidney Function Test (KFT)', 'Biochemistry', 650),
('Uric Acid', 'Biochemistry', 200),
('Serum Creatinine', 'Biochemistry', 180),
('Blood Urea', 'Biochemistry', 150),
('RA Factor', 'Biochemistry', 300),
('CRP (Turbidimetric method)', 'Biochemistry', 350),
('Thyroid Profile (T3, T4, TSH)', 'Endocrinology', 500),
('Vitamin D (25-OH)', 'Endocrinology', 900),
('Vitamin B12', 'Endocrinology', 800),
('Urine Routine', 'Pathology', 150),
('Stool Routine', 'Pathology', 150),
('Widal Test', 'Microbiology', 200),
('Dengue NS1/IgG/IgM', 'Microbiology', 900),
('Malaria Antigen Test', 'Microbiology', 300),
('COVID-19 RTPCR', 'Microbiology', 800),
('HIV Test', 'Microbiology', 400),
('HBsAg (Hepatitis B)', 'Microbiology', 350),
('X-Ray Chest', 'Radiology', 400),
('Ultrasound Abdomen (USG)', 'Radiology', 1200),
('ECG (Electrocardiogram)', 'Cardiology', 250),
('2D Echo', 'Cardiology', 1500);

-- default admin login -> username: admin / password: admin123
-- (password hash generated using SHA-256, see PasswordUtil.java)
INSERT INTO users (full_name, username, password, email, role) VALUES
('Admin', 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin@krupacare.com', 'ADMIN');
