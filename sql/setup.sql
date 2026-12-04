
CREATE DATABASE IF NOT EXISTS lab_equipment_db;
USE lab_equipment_db;


CREATE TABLE IF NOT EXISTS equipment (
    equipment_id  VARCHAR(10)  PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    total_qty     INT          NOT NULL,
    available_qty INT          NOT NULL,
    condition_status VARCHAR(20) DEFAULT 'GOOD'
);


CREATE TABLE IF NOT EXISTS student (
    student_id VARCHAR(15) PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    department VARCHAR(50)  NOT NULL
);


CREATE TABLE IF NOT EXISTS checkout_record (
    record_id       INT AUTO_INCREMENT PRIMARY KEY,
    equipment_id    VARCHAR(10)  NOT NULL,
    student_id      VARCHAR(15)  NOT NULL,
    checkout_date   DATE         NOT NULL,
    due_date        DATE         NOT NULL,
    return_date     DATE         DEFAULT NULL,
    return_condition VARCHAR(20) DEFAULT NULL,
    FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id),
    FOREIGN KEY (student_id)   REFERENCES student(student_id)
);

INSERT INTO equipment VALUES ('EQ001', 'Oscilloscope',    5, 5, 'GOOD');
INSERT INTO equipment VALUES ('EQ002', 'Multimeter',     10, 10, 'GOOD');
INSERT INTO equipment VALUES ('EQ003', 'Function Generator', 3, 3, 'GOOD');
INSERT INTO equipment VALUES ('EQ004', 'Soldering Iron',  8, 8, 'GOOD');
INSERT INTO equipment VALUES ('EQ005', 'Breadboard',     20, 20, 'GOOD');

INSERT INTO student VALUES ('STU001', 'Rahul Sharma',   'ECE');
INSERT INTO student VALUES ('STU002', 'Priya Patel',    'CSE');
INSERT INTO student VALUES ('STU003', 'Amit Kumar',     'EEE');
INSERT INTO student VALUES ('STU004', 'Sneha Reddy',    'ECE');
INSERT INTO student VALUES ('STU005', 'Vikram Singh',   'MECH');
