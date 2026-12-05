-- ============================================================================
-- ESD Mini Project - Problem Statement 3.4: Faculty Display TimeTable
-- File: insert_faculty_timetable.sql
-- Purpose: Realistic Academic ERP seed data covering:
--   - Separate Google OAuth Admin (pcaps.personal@gmail.com) & Normal User
--     Faculty (praful0124@gmail.com) accounts
--   - Multiple faculty, courses, specializations, and timetable slots
--   - Edge cases: course with 0 enrolled students (CS705), faculty with 0
--     assigned courses (Meera Iyer), multi-specialization courses (CS513, CS602),
--     and disabled user account (disabled.faculty@iiitb.ac.in)
-- ============================================================================

USE academic_erp;

-- 1. Departments
INSERT INTO departments (department_id, name, capacity) VALUES
(1, 'Computer Science & Engineering', 40),
(2, 'Data Science & Artificial Intelligence', 30),
(3, 'Electronics & Communication Engineering', 30),
(4, 'Academic Administration', 15);

-- 2. Employees (Faculty & Staff)
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
(1, 'Praful', 'Pradhan', 'praful0124@gmail.com', 'Associate Professor', NULL, 1),
(2, 'Ananya', 'Rao', 'ananya.rao@iiitb.ac.in', 'Professor', NULL, 2),
(3, 'Vikram', 'Mehta', 'vikram.mehta@iiitb.ac.in', 'Assistant Professor', NULL, 1),
(4, 'Meera', 'Iyer', 'meera.iyer@iiitb.ac.in', 'Assistant Professor', NULL, 3),
(5, 'Admin', 'AcademicOffice', 'pcaps.personal@gmail.com', 'Academic Administrator', NULL, 4);

-- 3. User Accounts (Google OAuth RBAC)
INSERT INTO user_accounts (user_id, email, full_name, role, is_active, employee_id) VALUES
(1, 'pcaps.personal@gmail.com', 'Academic ERP Admin', 'ADMIN', TRUE, 5),
(2, 'praful0124@gmail.com', 'Prof. Praful Pradhan', 'FACULTY', TRUE, 1),
(3, 'ananya.rao@iiitb.ac.in', 'Prof. Ananya Rao', 'FACULTY', TRUE, 2),
(4, 'vikram.mehta@iiitb.ac.in', 'Prof. Vikram Mehta', 'FACULTY', TRUE, 3),
(5, 'meera.iyer@iiitb.ac.in', 'Prof. Meera Iyer', 'FACULTY', TRUE, 4),
(6, 'disabled.faculty@iiitb.ac.in', 'Inactive Faculty Demo', 'FACULTY', FALSE, NULL);

-- 4. Domains
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE', '2025', 120, 'B.Tech / B.E.'),
(2, 'M.Tech CSE', '2026', 140, 'B.Tech / B.E.'),
(3, 'iM.Tech CSE', '2026', 90, '10+2'),
(4, 'M.Tech ECE', '2026', 75, 'B.Tech / B.E.');

-- 5. Specialisation
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'TS-CS', 'Theory & Systems for Computing', 'Core systems architecture, distributed systems, and enterprise engineering', 2026, 20),
(2, 'AI-DS', 'Artificial Intelligence & Data Science', 'Machine learning, statistical modeling, and scalable data pipelines', 2026, 20),
(3, 'NC', 'Networking & Communication', 'Cloud networking, protocols, and distributed communication infrastructure', 2026, 20),
(4, 'VLSI', 'VLSI & Embedded Systems', 'SoC design, hardware verification, and embedded architectures', 2026, 20);

-- 6. Courses
INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS513', 'Enterprise Software Development', 'Full-stack enterprise architecture, REST APIs, ORM, OAuth2 RBAC, and React frontends.', 2026, 'Term 1', 'Prof. Praful Pradhan', 4, 60),
(2, 'CS511', 'Algorithms & Data Structures', 'Asymptotic analysis, graph algorithms, dynamic programming, and randomized algorithms.', 2026, 'Term 1', 'Prof. Praful Pradhan', 4, 80),
(3, 'CS602', 'Distributed Cloud Systems', 'Consensus protocols, replication, fault tolerance, and microservices.', 2026, 'Term 1', 'Prof. Praful Pradhan', 4, 40),
(4, 'CS705', 'Seminar in Software Architecture', 'Research seminar on domain-driven design and evolutionary architectures (0 students demo).', 2026, 'Term 1', 'Prof. Praful Pradhan', 2, 25),
(5, 'AI501', 'Machine Learning', 'Supervised, unsupervised learning, optimization, and deep neural foundations.', 2026, 'Term 1', 'Prof. Ananya Rao', 4, 70),
(6, 'CS520', 'Database Management Systems', 'Relational algebra, indexing, query optimization, transactions, and recovery.', 2026, 'Term 1', 'Prof. Vikram Mehta', 4, 65),
(7, 'NC510', 'Advanced Computer Networks', 'Software-defined networking, congestion control, and high-speed switching.', 2026, 'Term 1', 'Prof. Vikram Mehta', 4, 45);

-- 7. Faculty_Courses
-- Prof. Praful Pradhan (employee_id = 1) teaches courses 1, 2, 3, 4
-- Prof. Ananya Rao (employee_id = 2) teaches course 5
-- Prof. Vikram Mehta (employee_id = 3) teaches courses 6, 7
-- Prof. Meera Iyer (employee_id = 4) intentionally has 0 courses
INSERT INTO faculty_courses (id, faculty, course_id) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 3),
(4, 1, 4),
(5, 2, 5),
(6, 3, 6),
(7, 3, 7);

-- 8. Course_Schedule
INSERT INTO course_schedule (id, course_id, time, day, room, building) VALUES
(1, 1, '09:30 - 11:00', 'MONDAY',    'C-101', 'Ramanujan Block'),
(2, 1, '09:30 - 11:00', 'WEDNESDAY', 'C-101', 'Ramanujan Block'),
(3, 2, '11:15 - 12:45', 'TUESDAY',   'A-204', 'Aryabhata Block'),
(4, 2, '11:15 - 12:45', 'THURSDAY',  'A-204', 'Aryabhata Block'),
(5, 3, '14:00 - 15:30', 'FRIDAY',    'L-302', 'Innovation Lab'),
(6, 4, '10:00 - 11:30', 'SATURDAY',  'S-105', 'Ramanujan Block'),
(7, 5, '09:30 - 11:00', 'TUESDAY',   'R-201', 'Ramanujan Block'),
(8, 5, '09:30 - 11:00', 'THURSDAY',  'R-201', 'Ramanujan Block'),
(9, 6, '14:00 - 15:30', 'MONDAY',    'A-102', 'Aryabhata Block'),
(10, 7, '15:45 - 17:15', 'WEDNESDAY', 'N-203', 'Innovation Lab');

-- 9. Specialisation_Course
INSERT INTO specialisation_course (id, specialisation_id, course_id) VALUES
(1, 1, 1), -- CS513 -> TS-CS
(2, 2, 1), -- CS513 -> AI-DS
(3, 1, 2), -- CS511 -> TS-CS
(4, 1, 3), -- CS602 -> TS-CS
(5, 3, 3), -- CS602 -> NC
(6, 1, 4), -- CS705 -> TS-CS
(7, 2, 5), -- AI501 -> AI-DS
(8, 1, 6), -- CS520 -> TS-CS
(9, 2, 6), -- CS520 -> AI-DS
(10, 3, 7); -- NC510 -> NC

-- 10. Students
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
(1,  'MT2026001', 'Aarav',    'Sharma',     'aarav.sharma@iiitb.ac.in',     NULL, 3.85, 24, 2028, 2, 1),
(2,  'MT2026002', 'Diya',     'Nair',       'diya.nair@iiitb.ac.in',        NULL, 3.92, 24, 2028, 2, 2),
(3,  'MT2026003', 'Rohan',    'Kulkarni',   'rohan.kulkarni@iiitb.ac.in',   NULL, 3.74, 20, 2028, 2, 1),
(4,  'MT2026004', 'Sneha',    'Deshmukh',   'sneha.deshmukh@iiitb.ac.in',   NULL, 3.88, 24, 2028, 2, 2),
(5,  'MT2026005', 'Kabir',    'Verma',      'kabir.verma@iiitb.ac.in',      NULL, 3.61, 20, 2028, 2, 3),
(6,  'MT2026006', 'Anjali',   'Menon',      'anjali.menon@iiitb.ac.in',     NULL, 3.79, 24, 2028, 2, 1),
(7,  'MT2026007', 'Siddharth','Joshi',      'siddharth.joshi@iiitb.ac.in',  NULL, 3.54, 16, 2028, 2, 3),
(8,  'MT2026008', 'Priya',    'Patel',      'priya.patel@iiitb.ac.in',      NULL, 3.96, 28, 2027, 1, 2),
(9,  'MT2026009', 'Aditya',   'Bhat',       'aditya.bhat@iiitb.ac.in',      NULL, 3.68, 20, 2028, 2, 1),
(10, 'MT2026010', 'Neha',     'Choudhary',  'neha.choudhary@iiitb.ac.in',   NULL, 3.81, 24, 2028, 2, 2),
(11, 'IMT2026011','Karan',    'Malhotra',   'karan.malhotra@iiitb.ac.in',   NULL, 3.72, 64, 2030, 3, 1),
(12, 'IMT2026012','Ishita',   'Sen',        'ishita.sen@iiitb.ac.in',       NULL, 3.89, 68, 2030, 3, 2),
(13, 'MT2026013', 'Dev',      'Agarwal',    'dev.agarwal@iiitb.ac.in',      NULL, 3.47, 16, 2028, 2, 3),
(14, 'MT2026014', 'Meghna',   'Krishnan',   'meghna.krishnan@iiitb.ac.in',  NULL, 3.91, 24, 2028, 2, 1),
(15, 'MT2026015', 'Arjun',    'Reddy',      'arjun.reddy@iiitb.ac.in',      NULL, 3.63, 20, 2028, 4, 4);

-- 11. Student_Courses
-- Course 1 (CS513 - Enterprise Software Development): 12 students
INSERT INTO student_courses (student_id, course_id, comments) VALUES
(1,  1, 'Core TS-CS elective'),
(2,  1, 'AI-DS cross-listed enrollment'),
(3,  1, 'Core TS-CS elective'),
(4,  1, 'AI-DS cross-listed enrollment'),
(5,  1, 'Approved credit registration'),
(6,  1, 'Core TS-CS elective'),
(8,  1, 'Senior batch elective'),
(9,  1, 'Core TS-CS elective'),
(10, 1, 'AI-DS cross-listed enrollment'),
(11, 1, 'iM.Tech systems track'),
(12, 1, 'iM.Tech AI track'),
(14, 1, 'Core TS-CS elective'),

-- Course 2 (CS511 - Algorithms & Data Structures): 8 students
(1,  2, 'Foundational core'),
(3,  2, 'Foundational core'),
(6,  2, 'Foundational core'),
(7,  2, 'Foundational core'),
(9,  2, 'Foundational core'),
(11, 2, 'Foundational core'),
(13, 2, 'Foundational core'),
(14, 2, 'Foundational core'),

-- Course 3 (CS602 - Distributed Cloud Systems): 6 students
(1,  3, 'Systems specialization'),
(5,  3, 'Networking specialization'),
(6,  3, 'Systems specialization'),
(7,  3, 'Networking specialization'),
(13, 3, 'Networking specialization'),
(14, 3, 'Systems specialization'),

-- Course 4 (CS705 - Seminar in Software Architecture): 0 students intentionally!

-- Course 5 (AI501 - Machine Learning, taught by Prof. Ananya Rao): 5 students
(2,  5, 'AI-DS core'),
(4,  5, 'AI-DS core'),
(8,  5, 'AI-DS core'),
(10, 5, 'AI-DS core'),
(12, 5, 'AI-DS core'),

-- Course 6 (CS520 - DBMS, taught by Prof. Vikram Mehta): 4 students
(1,  6, 'Systems elective'),
(2,  6, 'Data engineering elective'),
(9,  6, 'Systems elective'),
(15, 6, 'Open elective'),

-- Course 7 (NC510 - Computer Networks, taught by Prof. Vikram Mehta): 3 students
(5,  7, 'NC core'),
(7,  7, 'NC core'),
(13, 7, 'NC core');
