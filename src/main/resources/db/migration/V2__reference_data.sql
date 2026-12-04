-- V2: reference data (roles, semesters, departments, subjects)

INSERT INTO roles (name) VALUES ('ROLE_STUDENT'), ('ROLE_ADMIN');

INSERT INTO semesters (semester_number, name) VALUES
    (1, 'Semester 1'), (2, 'Semester 2'), (3, 'Semester 3'), (4, 'Semester 4'),
    (5, 'Semester 5'), (6, 'Semester 6'), (7, 'Semester 7'), (8, 'Semester 8');

INSERT INTO departments (name) VALUES
    ('Computer Science'),
    ('Information Technology'),
    ('Electronics and Communication'),
    ('Mechanical Engineering');

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'CS301', 'Data Structures', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Computer Science' AND s.semester_number = 3;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'CS302', 'Database Management Systems', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Computer Science' AND s.semester_number = 4;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'CS303', 'Operating Systems', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Computer Science' AND s.semester_number = 4;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'CS304', 'Computer Networks', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Computer Science' AND s.semester_number = 5;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'CS306', 'DevOps and Cloud Computing', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Computer Science' AND s.semester_number = 6;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'IT301', 'Web Technologies', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Information Technology' AND s.semester_number = 5;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'EC201', 'Digital Electronics', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Electronics and Communication' AND s.semester_number = 3;

INSERT INTO subjects (code, name, department_id, semester_id)
SELECT 'ME201', 'Thermodynamics', d.id, s.id FROM departments d, semesters s
WHERE d.name = 'Mechanical Engineering' AND s.semester_number = 3;
