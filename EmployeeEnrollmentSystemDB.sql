CREATE DATABASE employee_enrollment_db;
USE employee_enrollment_db;

--  TABLE 1: users
CREATE TABLE users (
    user_id        INT           AUTO_INCREMENT PRIMARY KEY,
    first_name     VARCHAR(50)   NOT NULL,
    last_name      VARCHAR(50)   NOT NULL,
    email          VARCHAR(100)  NOT NULL UNIQUE,
    phone          VARCHAR(15),
    address        VARCHAR(255),
    password       VARCHAR(255)  NOT NULL,
    role           ENUM('Admin','HR','Employee') NOT NULL DEFAULT 'Employee',
    department     VARCHAR(100),
    position       VARCHAR(100),
    salary         DECIMAL(10,2) NOT NULL DEFAULT 0.00,  -- Always 0 for Admin
    status         ENUM('Pending','Verified','Rejected','Inactive') NOT NULL DEFAULT 'Pending',
    profile_image  VARCHAR(255),
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
 
--  TABLE 2: documents
CREATE TABLE documents (
    doc_id         INT           AUTO_INCREMENT PRIMARY KEY,
    user_id        INT           NOT NULL,
    doc_type       VARCHAR(100)  NOT NULL,   -- Citizenship, Passport, Degree, etc.
    file_name      VARCHAR(255)  NOT NULL,
    file_path      VARCHAR(500)  NOT NULL,
    upload_date    DATE          NOT NULL,
    verified       BOOLEAN       DEFAULT FALSE,
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
 
--  TABLE 3: leave_requests
CREATE TABLE leave_requests (
    leave_id       INT           AUTO_INCREMENT PRIMARY KEY,
    user_id        INT           NOT NULL,
    leave_type     ENUM('Annual','Sick','Casual','Maternity','Emergency') NOT NULL,
    start_date     DATE          NOT NULL,
    end_date       DATE          NOT NULL,
    reason         TEXT,
    status         ENUM('Pending','Approved','Rejected') NOT NULL DEFAULT 'Pending',
    reviewed_by    INT,                                -- FK to users(user_id) - the Admin who approved
    leave_letter   TEXT,                              -- Auto-generated approval letter
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)     REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(user_id) ON DELETE SET NULL
);
 
--  TABLE 4: attendance

CREATE TABLE attendance (
    attendance_id  INT           AUTO_INCREMENT PRIMARY KEY,
    user_id        INT           NOT NULL,
    attendance_date DATE         NOT NULL,
    status         ENUM('Present','Absent','Late','Half-Day') NOT NULL DEFAULT 'Present',
    marked_by      INT,                                -- FK to users(user_id) - who marked it
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_attendance (user_id, attendance_date),  -- one record per employee per day
    FOREIGN KEY (user_id)   REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (marked_by) REFERENCES users(user_id) ON DELETE SET NULL
);
 
--  TABLE 5: salary_deductions
CREATE TABLE salary_deductions (
    deduction_id     INT           AUTO_INCREMENT PRIMARY KEY,
    user_id          INT           NOT NULL,
    leave_id         INT,                              -- which leave caused this deduction
    deduction_month  VARCHAR(7)    NOT NULL,           -- format: YYYY-MM  e.g. '2025-04'
    days_deducted    INT           NOT NULL DEFAULT 0,
    amount_deducted  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    reason           VARCHAR(255),
    created_at       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)  REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (leave_id) REFERENCES leave_requests(leave_id) ON DELETE SET NULL
);
 
--  TABLE 6: salary_slips
CREATE TABLE salary_slips (
    slip_id          INT           AUTO_INCREMENT PRIMARY KEY,
    user_id          INT           NOT NULL,
    slip_month       VARCHAR(7)    NOT NULL,           -- format: YYYY-MM
    base_salary      DECIMAL(10,2) NOT NULL,
    total_deduction  DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    net_salary       DECIMAL(10,2) NOT NULL,
    working_days     INT           NOT NULL DEFAULT 26,
    days_present     INT           NOT NULL DEFAULT 0,
    days_absent      INT           NOT NULL DEFAULT 0,
    generated_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_slip (user_id, slip_month),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
 
--  TABLE 7: notifications
CREATE TABLE notifications (
    notif_id       INT           AUTO_INCREMENT PRIMARY KEY,
    user_id        INT           NOT NULL,
    title          VARCHAR(150)  NOT NULL,
    message        TEXT          NOT NULL,
    is_read        BOOLEAN       DEFAULT FALSE,
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
 
--  TABLE 8: departments
CREATE TABLE departments (
    dept_id        INT           AUTO_INCREMENT PRIMARY KEY,
    dept_name      VARCHAR(100)  NOT NULL UNIQUE,
    description    VARCHAR(255),
    created_at     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);
 

INSERT INTO departments (dept_name, description) VALUES
    ('IT',         'Information Technology Department'),
    ('HR',         'Human Resources Department'),
    ('Finance',    'Finance and Accounts Department'),
    ('Marketing',  'Marketing and Sales Department'),
    ('Operations', 'Operations Management Department');
 

INSERT INTO users (
    first_name, last_name, email, phone, address,
    password, role, department, position, salary, status
) VALUES (
    'System', 'Admin', 'admin@ees.com', '9800000000', 'Headquarters',
    'admin123', 'Admin', 'Administration', 'System Administrator', 0.00, 'Verified'
);
 

-- Sample HR employee
INSERT INTO users (
    first_name, last_name, email, phone, address,
    password, role, department, position, salary, status
) VALUES (
    'Sita', 'Sharma', 'sita@ees.com', '9801234567', 'Kathmandu',
    'sita123', 'HR', 'HR', 'HR Officer', 45000.00, 'Verified'
);
 
-- Sample Employee 1
INSERT INTO users (
    first_name, last_name, email, phone, address,
    password, role, department, position, salary, status
) VALUES (
    'Ram', 'Thapa', 'ram@ees.com', '9812345678', 'Lalitpur',
    'ram123', 'Employee', 'IT', 'Software Developer', 55000.00, 'Verified'
);
 
-- Sample Employee 2 (Pending - not yet verified)
INSERT INTO users (
    first_name, last_name, email, phone, address,
    password, role, department, position, salary, status
) VALUES (
    'Gita', 'Karki', 'gita@ees.com', '9823456789', 'Bhaktapur',
    'gita123', 'Employee', 'Finance', 'Accountant', 40000.00, 'Pending'
);
 

SHOW TABLES;
 
SELECT user_id, first_name, last_name, email, role, salary, status
FROM users;
 

select * from users;