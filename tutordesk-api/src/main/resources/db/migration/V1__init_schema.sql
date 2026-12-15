-- 1. Unified Users (Auth + RBAC)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('OWNER', 'MANAGER', 'TEACHER', 'STUDENT') NOT NULL,
    must_reset_password BOOLEAN NOT NULL DEFAULT TRUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Branches
CREATE TABLE branches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    address VARCHAR(255),
    manager_id BIGINT UNIQUE,
    share_type ENUM('FIXED', 'PERCENTAGE') NOT NULL DEFAULT 'PERCENTAGE',
    share_value DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_branch_manager FOREIGN KEY (manager_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Subjects
CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    class_level TINYINT NOT NULL CHECK (class_level BETWEEN 1 AND 12)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Teachers
CREATE TABLE teachers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    branch_id BIGINT NOT NULL,
    salary_type ENUM('FIXED_MONTHLY', 'PER_SESSION', 'ATTENDANCE_PRORATED') NOT NULL DEFAULT 'FIXED_MONTHLY',
    base_salary DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    joined_date DATE NOT NULL,
    CONSTRAINT fk_teacher_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_teacher_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    INDEX idx_teacher_branch (branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Teacher-Subjects Mapping
CREATE TABLE teacher_subjects (
    teacher_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    PRIMARY KEY (teacher_id, subject_id),
    CONSTRAINT fk_ts_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    CONSTRAINT fk_ts_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. Students
CREATE TABLE students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE NULL, -- Reserved for v2 Student Login
    branch_id BIGINT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    class_level TINYINT NOT NULL CHECK (class_level BETWEEN 1 AND 12),
    guardian_phone VARCHAR(15) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_student_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    INDEX idx_student_branch (branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Batches
CREATE TABLE batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    class_level TINYINT NOT NULL CHECK (class_level BETWEEN 1 AND 12),
    subject_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    academic_year VARCHAR(15) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_batch_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_batch_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_batch_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    INDEX idx_batch_branch (branch_id),
    INDEX idx_batch_teacher (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Batch Enrollment
CREATE TABLE batch_students (
    batch_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (batch_id, student_id),
    CONSTRAINT fk_bs_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    CONSTRAINT fk_bs_student FOREIGN KEY (student_id) REFERENCES students(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Timetables
CREATE TABLE timetables (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    day_of_week ENUM('MON', 'TUE', 'WED', 'THU', 'FRI', 'SAT', 'SUN') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    CONSTRAINT fk_tt_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    CONSTRAINT fk_tt_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    INDEX idx_tt_teacher_day (teacher_id, day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Study Materials (Files stored in AWS S3)
CREATE TABLE study_materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    class_level TINYINT NOT NULL CHECK (class_level BETWEEN 1 AND 12),
    title VARCHAR(150) NOT NULL,
    s3_key VARCHAR(500) NOT NULL,
    file_url VARCHAR(1000) NOT NULL,
    uploaded_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sm_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_sm_user FOREIGN KEY (uploaded_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. Student Attendance
CREATE TABLE student_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    batch_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'LATE') NOT NULL,
    marked_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_batch_date (student_id, batch_id, attendance_date),
    CONSTRAINT fk_sa_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_sa_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    CONSTRAINT fk_sa_marker FOREIGN KEY (marked_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 12. Teacher Attendance
CREATE TABLE teacher_attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('PRESENT', 'ABSENT', 'HALF_DAY') NOT NULL,
    marked_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_teacher_date (teacher_id, attendance_date),
    CONSTRAINT fk_ta_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    CONSTRAINT fk_ta_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_ta_marker FOREIGN KEY (marked_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 13. Master Tests (Owner Templates)
CREATE TABLE master_tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    class_level TINYINT NOT NULL CHECK (class_level BETWEEN 1 AND 12),
    title VARCHAR(150) NOT NULL,
    total_marks INT NOT NULL,
    s3_key VARCHAR(500),
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mt_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_mt_creator FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 14. Batch Tests (Scheduled Instances)
CREATE TABLE batch_tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    master_test_id BIGINT NULL,
    teacher_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    test_date DATE NOT NULL,
    total_marks INT NOT NULL,
    CONSTRAINT fk_bt_batch FOREIGN KEY (batch_id) REFERENCES batches(id),
    CONSTRAINT fk_bt_master FOREIGN KEY (master_test_id) REFERENCES master_tests(id),
    CONSTRAINT fk_bt_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 15. Student Marks
CREATE TABLE student_marks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    marks_obtained DECIMAL(5, 2) NOT NULL,
    is_passed BOOLEAN NOT NULL,
    remarks VARCHAR(255),
    UNIQUE KEY uq_test_student (batch_test_id, student_id),
    CONSTRAINT fk_marks_test FOREIGN KEY (batch_test_id) REFERENCES batch_tests(id),
    CONSTRAINT fk_marks_student FOREIGN KEY (student_id) REFERENCES students(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 16. Student Fees
CREATE TABLE student_fees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    billing_month CHAR(7) NOT NULL, -- Format: 'YYYY-MM'
    amount_due DECIMAL(10, 2) NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status ENUM('PENDING', 'PARTIAL', 'PAID') NOT NULL DEFAULT 'PENDING',
    due_date DATE NOT NULL,
    paid_at TIMESTAMP NULL,
    CONSTRAINT fk_fee_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_fee_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    INDEX idx_fee_branch_month (branch_id, billing_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 17. Teacher Salaries
CREATE TABLE teacher_salaries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    salary_month CHAR(7) NOT NULL, -- Format: 'YYYY-MM'
    days_present INT NOT NULL DEFAULT 0,
    net_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'PAID') NOT NULL DEFAULT 'PENDING',
    paid_at TIMESTAMP NULL,
    UNIQUE KEY uq_teacher_salary_month (teacher_id, salary_month),
    CONSTRAINT fk_sal_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id),
    CONSTRAINT fk_sal_branch FOREIGN KEY (branch_id) REFERENCES branches(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 18. Revenue Shares (Branch -> Owner)
CREATE TABLE revenue_shares (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    branch_id BIGINT NOT NULL,
    billing_month CHAR(7) NOT NULL, -- Format: 'YYYY-MM'
    expected_amount DECIMAL(10, 2) NOT NULL,
    paid_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    status ENUM('PENDING', 'SUBMITTED', 'VERIFIED') NOT NULL DEFAULT 'PENDING',
    payment_ref VARCHAR(100),
    paid_at TIMESTAMP NULL,
    verified_by BIGINT NULL,
    UNIQUE KEY uq_branch_share_month (branch_id, billing_month),
    CONSTRAINT fk_rev_branch FOREIGN KEY (branch_id) REFERENCES branches(id),
    CONSTRAINT fk_rev_verifier FOREIGN KEY (verified_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;