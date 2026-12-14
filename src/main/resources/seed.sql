-- Seed Data for School Management System

-- 1. Faculty
INSERT INTO faculty (id, emp_code, name, subject, qualification, phone, email, joining_date, salary) VALUES
(1, 'EMP001', 'Dr. Robert Smith', 'Mathematics', 'Ph.D in Mathematics', '9876543210', 'rsmith@school.edu', '2020-08-01', 65000.00),
(2, 'EMP002', 'Sarah Johnson', 'Science', 'M.Sc Physics', '9876543211', 'sjohnson@school.edu', '2021-06-15', 58000.00),
(3, 'EMP003', 'Michael Brown', 'English', 'M.A English Literature', '9876543212', 'mbrown@school.edu', '2022-01-10', 52000.00);

-- 2. Students
INSERT INTO students (id, roll_no, name, dob, gender, class_name, section, guardian_name, phone, email, address, admission_date) VALUES
(1, 'R1001', 'Alice Green', '2008-05-14', 'FEMALE', 'Class 10', 'A', 'David Green', '9123456780', 'alice@school.edu', '12 Elm Street, Springfield', '2023-04-01'),
(2, 'R1002', 'Bob White', '2008-07-22', 'MALE', 'Class 10', 'A', 'Mark White', '9123456781', 'bob@school.edu', '45 Oak Avenue, Springfield', '2023-04-01'),
(3, 'R1003', 'Charlie Black', '2008-09-10', 'MALE', 'Class 10', 'A', 'Thomas Black', '9123456782', 'charlie@school.edu', '78 Pine Lane, Springfield', '2023-04-01'),
(4, 'R1004', 'Diana Ross', '2008-11-03', 'FEMALE', 'Class 10', 'A', 'Joseph Ross', '9123456783', 'diana@school.edu', '101 Maple Drive, Springfield', '2023-04-01'),
(5, 'R1005', 'Ethan Hunt', '2008-03-18', 'MALE', 'Class 10', 'B', 'William Hunt', '9123456784', 'ethan@school.edu', '55 Cedar Street, Springfield', '2023-04-01'),
(6, 'R1006', 'Fiona Gallagher', '2008-12-25', 'FEMALE', 'Class 10', 'B', 'Frank Gallagher', '9123456785', 'fiona@school.edu', '89 Birch Way, Springfield', '2023-04-01'),
(7, 'R1007', 'George Clark', '2008-06-30', 'MALE', 'Class 10', 'B', 'Arthur Clark', '9123456786', 'george@school.edu', '14 Walnut St, Springfield', '2023-04-01'),
(8, 'R0901', 'Hannah Abbott', '2009-02-14', 'FEMALE', 'Class 9', 'A', 'Philip Abbott', '9123456787', 'hannah@school.edu', '33 Willow Ave, Springfield', '2024-04-01'),
(9, 'R0902', 'Ian Malcolm', '2009-04-20', 'MALE', 'Class 9', 'A', 'Jeff Malcolm', '9123456788', 'ian@school.edu', '67 Aspen Rd, Springfield', '2024-04-01'),
(10, 'R0903', 'Julia Roberts', '2009-10-08', 'FEMALE', 'Class 9', 'A', 'Eric Roberts', '9123456789', 'julia@school.edu', '92 Spruce Blvd, Springfield', '2024-04-01');

-- 3. Users (admin: Admin@123, teachers: Teacher@123, students: Student@123)
-- Admin
INSERT INTO users (id, username, password_hash, salt, role, linked_id, active) VALUES
(1, 'admin', '36c492f22a574bb9db8afa9d6f7792257c73ac009ac06e31f531a6395a1bcf12', '89a266b02c7db1d0cdb1b29693384a1b', 'ADMIN', NULL, TRUE);

-- Teachers (password: Teacher@123)
INSERT INTO users (id, username, password_hash, salt, role, linked_id, active) VALUES
(2, 'teacher1', '56ed9328ae37e624173897628cac2fb1e542ceb4b5e5f15f5a213fd5b127bfc7', '29947e679223dafed488fd690f8c9e60', 'TEACHER', 1, TRUE),
(3, 'teacher2', '56ed9328ae37e624173897628cac2fb1e542ceb4b5e5f15f5a213fd5b127bfc7', '29947e679223dafed488fd690f8c9e60', 'TEACHER', 2, TRUE),
(4, 'teacher3', '56ed9328ae37e624173897628cac2fb1e542ceb4b5e5f15f5a213fd5b127bfc7', '29947e679223dafed488fd690f8c9e60', 'TEACHER', 3, TRUE);

-- Students (password: Student@123)
INSERT INTO users (id, username, password_hash, salt, role, linked_id, active) VALUES
(5, 'student1', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 1, TRUE),
(6, 'student2', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 2, TRUE),
(7, 'student3', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 3, TRUE),
(8, 'student4', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 4, TRUE),
(9, 'student5', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 5, TRUE),
(10, 'student6', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 6, TRUE),
(11, 'student7', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 7, TRUE),
(12, 'student8', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 8, TRUE),
(13, 'student9', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 9, TRUE),
(14, 'student10', '7a1e41c676228f844219284b1b92a131773787c3977b8aa5e1b73dbc1e1146f0', '4f8f5907600c883bead061f8fe5779c4', 'STUDENT', 10, TRUE);

-- 4. Subjects
INSERT INTO subjects (id, name, class_name) VALUES
(1, 'Mathematics', 'Class 10'),
(2, 'Science', 'Class 10'),
(3, 'English', 'Class 10'),
(4, 'Social Studies', 'Class 10'),
(5, 'Computer Science', 'Class 10'),
(6, 'Mathematics', 'Class 9'),
(7, 'Science', 'Class 9'),
(8, 'English', 'Class 9'),
(9, 'Social Studies', 'Class 9'),
(10, 'Computer Science', 'Class 9');

-- 5. Exams
INSERT INTO exams (id, name, class_name, exam_date, max_marks) VALUES
(1, 'Mid-Term Exam 2026', 'Class 10', '2026-09-15', 100),
(2, 'Final Term Exam 2026', 'Class 10', '2026-11-20', 100),
(3, 'Mid-Term Exam 2026', 'Class 9', '2026-09-16', 100);

-- 6. Marks (Mid-Term Exam 2026 for Class 10 students)
INSERT INTO marks (student_id, exam_id, subject_id, marks_obtained) VALUES
-- Alice Green (id 1)
(1, 1, 1, 95.50), (1, 1, 2, 92.00), (1, 1, 3, 88.50), (1, 1, 4, 91.00), (1, 1, 5, 98.00),
-- Bob White (id 2)
(2, 1, 1, 82.00), (2, 1, 2, 79.50), (2, 1, 3, 75.00), (2, 1, 4, 80.00), (2, 1, 5, 85.00),
-- Charlie Black (id 3)
(3, 1, 1, 70.00), (3, 1, 2, 68.50), (3, 1, 3, 72.00), (3, 1, 4, 65.00), (3, 1, 5, 74.00),
-- Diana Ross (id 4)
(4, 1, 1, 89.00), (4, 1, 2, 91.50), (4, 1, 3, 94.00), (4, 1, 4, 87.50), (4, 1, 5, 96.00),
-- Ethan Hunt (id 5)
(5, 1, 1, 91.00), (5, 1, 2, 88.00), (5, 1, 3, 85.00), (5, 1, 4, 82.50), (5, 1, 5, 90.00),
-- Fiona Gallagher (id 6)
(6, 1, 1, 64.00), (6, 1, 2, 59.00), (6, 1, 3, 68.00), (6, 1, 4, 62.00), (6, 1, 5, 70.00),
-- George Clark (id 7)
(7, 1, 1, 78.00), (7, 1, 2, 81.00), (7, 1, 3, 79.00), (7, 1, 4, 76.50), (7, 1, 5, 84.00);

-- 7. Fee Structure
INSERT INTO fee_structure (id, class_name, fee_type, amount, due_date) VALUES
(1, 'Class 10', 'Tuition Fee (Term 1)', 25000.00, '2026-06-30'),
(2, 'Class 10', 'Computer Lab Fee', 5000.00, '2026-07-15'),
(3, 'Class 10', 'Sports & Activity Fee', 3000.00, '2026-07-15'),
(4, 'Class 9', 'Tuition Fee (Term 1)', 22000.00, '2026-06-30'),
(5, 'Class 9', 'Computer Lab Fee', 4500.00, '2026-07-15');

-- 8. Fee Payments
INSERT INTO fee_payments (id, receipt_no, student_id, fee_structure_id, amount_paid, payment_date, payment_mode, remarks) VALUES
(1, 'RCP-202610-0001', 1, 1, 25000.00, '2026-06-25', 'ONLINE', 'Term 1 Tuition full payment via NetBanking'),
(2, 'RCP-202610-0002', 1, 2, 5000.00, '2026-07-02', 'CARD', 'Computer lab fee paid'),
(3, 'RCP-202610-0003', 2, 1, 25000.00, '2026-06-28', 'CASH', 'Tuition fee cash payment at counter'),
(4, 'RCP-202610-0004', 3, 1, 15000.00, '2026-06-30', 'CHEQUE', 'Partial tuition fee Cheque #492810'),
(5, 'RCP-202610-0005', 4, 1, 25000.00, '2026-06-20', 'ONLINE', 'Tuition fee full payment'),
(6, 'RCP-202610-0006', 5, 1, 25000.00, '2026-06-27', 'ONLINE', 'Tuition fee paid in full');

-- 9. Leave Requests
INSERT INTO leave_requests (id, applicant_type, applicant_id, from_date, to_date, reason, status, reviewed_by, applied_on, review_remarks) VALUES
(1, 'STUDENT', 1, '2026-10-10', '2026-10-12', 'Family function out of town', 'APPROVED', 'teacher1', '2026-10-08 09:30:00', 'Approved. Make sure to complete homework.'),
(2, 'STUDENT', 2, '2026-10-25', '2026-10-26', 'Viral fever and doctor consultation', 'PENDING', NULL, '2026-10-24 14:15:00', NULL),
(3, 'STUDENT', 3, '2026-10-05', '2026-10-07', 'Sports tournament participation', 'APPROVED', 'admin', '2026-10-02 11:00:00', 'Permission granted for state tournament.'),
(4, 'FACULTY', 1, '2026-11-02', '2026-11-04', 'Attending National Mathematics Conference', 'PENDING', NULL, '2026-10-20 10:00:00', NULL),
(5, 'FACULTY', 2, '2026-09-18', '2026-09-19', 'Personal urgent commitment', 'APPROVED', 'admin', '2026-09-15 16:45:00', 'Approved with substitute arranged.');
