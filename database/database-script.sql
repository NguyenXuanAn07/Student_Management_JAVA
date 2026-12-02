-- Student Management System: initial MySQL schema
-- Run this script in MySQL Workbench or the mysql client.
CREATE DATABASE IF NOT EXISTS student_mgmt
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE student_mgmt;

CREATE TABLE IF NOT EXISTS departments (
  department_id INT PRIMARY KEY AUTO_INCREMENT,
  department_code VARCHAR(20) NOT NULL UNIQUE,
  department_name VARCHAR(120) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
  student_id INT PRIMARY KEY AUTO_INCREMENT,
  student_code VARCHAR(30) NOT NULL UNIQUE,
  full_name VARCHAR(150) NOT NULL,
  date_of_birth DATE NULL,
  gender ENUM('Nam','Nữ','Khác') NULL,
  email VARCHAR(150) NULL UNIQUE,
  phone VARCHAR(30) NULL,
  department_id INT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_students_department FOREIGN KEY (department_id)
    REFERENCES departments(department_id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS subjects (
  subject_id INT PRIMARY KEY AUTO_INCREMENT,
  subject_code VARCHAR(30) NOT NULL UNIQUE,
  subject_name VARCHAR(150) NOT NULL,
  credits TINYINT UNSIGNED NOT NULL,
  CONSTRAINT chk_subject_credits CHECK (credits BETWEEN 1 AND 30)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS grades (
  grade_id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  subject_id INT NOT NULL,
  semester VARCHAR(20) NOT NULL,
  academic_year VARCHAR(20) NOT NULL,
  score DECIMAL(4,2) NULL,
  CONSTRAINT uq_grade_attempt UNIQUE (student_id, subject_id, semester, academic_year),
  CONSTRAINT chk_grade_score CHECK (score IS NULL OR score BETWEEN 0 AND 10),
  CONSTRAINT fk_grades_student FOREIGN KEY (student_id)
    REFERENCES students(student_id) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_grades_subject FOREIGN KEY (subject_id)
    REFERENCES subjects(subject_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_students_name ON students(full_name);
CREATE INDEX idx_grades_student ON grades(student_id);
CREATE INDEX idx_grades_subject ON grades(subject_id);

-- Reporting example: average score per student, weighted by subject credits.
CREATE OR REPLACE VIEW v_student_gpa AS
SELECT s.student_id, s.student_code, s.full_name,
       ROUND(SUM(g.score * sub.credits) / NULLIF(SUM(sub.credits), 0), 2) AS gpa
FROM students s
LEFT JOIN grades g ON g.student_id = s.student_id AND g.score IS NOT NULL
LEFT JOIN subjects sub ON sub.subject_id = g.subject_id
GROUP BY s.student_id, s.student_code, s.full_name;