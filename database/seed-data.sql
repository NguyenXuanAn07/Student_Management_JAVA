USE student_mgmt;

INSERT INTO departments (department_code, department_name) VALUES
('CNTT', 'Công nghệ thông tin'),
('QTKD', 'Quản trị kinh doanh')
ON DUPLICATE KEY UPDATE department_name = VALUES(department_name);

INSERT INTO students (student_code, full_name, date_of_birth, gender, email, phone, department_id) VALUES
('SV001', 'Nguyễn Minh Anh', '2004-03-15', 'Nữ', 'sv001@example.edu', '0900000001', (SELECT department_id FROM departments WHERE department_code = 'CNTT')),
('SV002', 'Trần Quốc Bảo', '2003-11-02', 'Nam', 'sv002@example.edu', '0900000002', (SELECT department_id FROM departments WHERE department_code = 'CNTT')),
('SV003', 'Lê Thu Hà', '2004-07-21', 'Nữ', 'sv003@example.edu', '0900000003', (SELECT department_id FROM departments WHERE department_code = 'QTKD'))
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name), date_of_birth = VALUES(date_of_birth), gender = VALUES(gender), phone = VALUES(phone), department_id = VALUES(department_id);

INSERT INTO subjects (subject_code, subject_name, credits) VALUES
('CS101', 'Nhập môn lập trình', 3),
('CS102', 'Cơ sở dữ liệu', 3),
('MA101', 'Toán rời rạc', 2)
ON DUPLICATE KEY UPDATE subject_name = VALUES(subject_name), credits = VALUES(credits);

INSERT INTO grades (student_id, subject_id, semester, academic_year, score)
-- SELECT s.student_id, sub.subject_id, sample.semester, sample.academic_year, sample.score
-- FROM (
--   SELECT 'SV001' student_code, 'CS101' subject_code, '1' semester, '2026-2027' academic_year, 8.50 score UNION ALL
--   SELECT 'SV001', 'CS102', '1', '2026-2027', 9.00 UNION ALL
--   SELECT 'SV002', 'CS101', '1', '2026-2027', 7.25 UNION ALL
--   SELECT 'SV002', 'MA101', '1', '2026-2027', 8.00 UNION ALL
--   SELECT 'SV003', 'MA101', '1', '2026-2027', 8.75
-- ) sample
-- JOIN students s ON s.student_code = sample.student_code
-- JOIN subjects sub ON sub.subject_code = sample.subject_code
-- ON DUPLICATE KEY UPDATE score = VALUES(score);