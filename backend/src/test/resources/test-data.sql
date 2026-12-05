INSERT INTO departments (department_id, name, capacity) VALUES
(1, 'Computer Science & Engineering', 40),
(2, 'Data Science & Artificial Intelligence', 30),
(3, 'Electronics & Communication Engineering', 30),
(4, 'Academic Administration', 15);

INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
(1, 'Praful', 'Pradhan', 'praful0124@gmail.com', 'Associate Professor', NULL, 1),
(2, 'Ananya', 'Rao', 'ananya.rao@iiitb.ac.in', 'Professor', NULL, 2),
(4, 'Meera', 'Iyer', 'meera.iyer@iiitb.ac.in', 'Assistant Professor', NULL, 3),
(5, 'Admin', 'AcademicOffice', 'pcaps.personal@gmail.com', 'Academic Administrator', NULL, 4);

INSERT INTO user_accounts (user_id, email, full_name, role, is_active, employee_id, created_at) VALUES
(1, 'pcaps.personal@gmail.com', 'Academic ERP Admin', 'ADMIN', TRUE, 5, CURRENT_TIMESTAMP),
(2, 'praful0124@gmail.com', 'Prof. Praful Pradhan', 'FACULTY', TRUE, 1, CURRENT_TIMESTAMP),
(3, 'ananya.rao@iiitb.ac.in', 'Prof. Ananya Rao', 'FACULTY', TRUE, 2, CURRENT_TIMESTAMP),
(4, 'meera.iyer@iiitb.ac.in', 'Prof. Meera Iyer', 'FACULTY', TRUE, 4, CURRENT_TIMESTAMP),
(5, 'disabled.faculty@iiitb.ac.in', 'Inactive Faculty', 'FACULTY', FALSE, NULL, CURRENT_TIMESTAMP);

INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
(1, 'M.Tech CSE', '2026', 140, 'B.Tech / B.E.');

INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
(1, 'TS-CS', 'Theory & Systems for Computing', 'Core systems', 2026, 20),
(2, 'AI-DS', 'Artificial Intelligence & Data Science', 'AI track', 2026, 20);

INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
(1, 'CS513', 'Enterprise Software Development', 'ESD course', 2026, 'Term 1', 'Prof. Praful Pradhan', 4, 60),
(2, 'CS511', 'Algorithms & Data Structures', 'Algorithms course', 2026, 'Term 1', 'Prof. Praful Pradhan', 4, 80),
(4, 'CS705', 'Seminar in Software Architecture', 'Empty seminar', 2026, 'Term 1', 'Prof. Praful Pradhan', 2, 1),
(5, 'AI501', 'Machine Learning', 'ML course', 2026, 'Term 1', 'Prof. Ananya Rao', 4, 70);

INSERT INTO faculty_courses (id, faculty, course_id) VALUES
(1, 1, 1),
(2, 1, 2),
(3, 1, 4),
(4, 2, 5);

INSERT INTO course_schedule (id, course_id, time, day, room, building) VALUES
(1, 1, '09:30 - 11:00', 'MONDAY', 'C-101', 'Ramanujan Block'),
(2, 2, '11:15 - 12:45', 'TUESDAY', 'A-204', 'Aryabhata Block'),
(3, 4, '10:00 - 11:30', 'SATURDAY', 'S-105', 'Ramanujan Block'),
(4, 5, '09:30 - 11:00', 'TUESDAY', 'R-201', 'Ramanujan Block');

INSERT INTO specialisation_course (id, specialisation_id, course_id) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 1, 2),
(4, 1, 4),
(5, 2, 5);

INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
(1, 'MT2026001', 'Aarav', 'Sharma', 'aarav.sharma@iiitb.ac.in', NULL, 3.85, 24, 2028, 1, 1),
(2, 'MT2026002', 'Diya', 'Nair', 'diya.nair@iiitb.ac.in', NULL, 3.92, 24, 2028, 1, 2);

INSERT INTO student_courses (id, student_id, course_id, comments) VALUES
(1, 1, 1, 'Core elective'),
(2, 2, 1, 'AI-DS cross-listed'),
(3, 2, 5, 'AI-DS core');
