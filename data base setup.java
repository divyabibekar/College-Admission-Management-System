CREATE DATABASE CollegeAdmissionDB;
USE CollegeAdmissionDB;

-- Table for storing students
CREATE TABLE Students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    marks FLOAT,
    course_id INT,
    status VARCHAR(20) DEFAULT 'Pending'
);

-- Table for storing available courses
CREATE TABLE Courses (
    course_id INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100),
    cutoff FLOAT
);

-- Table for applications (student applies for a course)
CREATE TABLE Applications (
    app_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT,
    course_id INT,
    merit FLOAT,
    status VARCHAR(20) DEFAULT 'Pending',
    FOREIGN KEY(student_id) REFERENCES Students(student_id),
    FOREIGN KEY(course_id) REFERENCES Courses(course_id)
);

/* Sample Course Data */
INSERT INTO Courses (course_name, cutoff)
VALUES ('Computer Science', 85.0), ('Electronics', 80.0), ('Mechanical', 75.0);
