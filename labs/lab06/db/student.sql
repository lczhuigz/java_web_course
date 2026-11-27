CREATE DATABASE IF NOT EXISTS student_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE student_db;

CREATE TABLE IF NOT EXISTS student (
    id     INT PRIMARY KEY AUTO_INCREMENT,
    sno    VARCHAR(20)  NOT NULL UNIQUE COMMENT '学号',
    name   VARCHAR(50)  NOT NULL        COMMENT '姓名',
    gender VARCHAR(4)                   COMMENT '性别',
    age    INT                          COMMENT '年龄',
    major  VARCHAR(50)                  COMMENT '专业'
    );

INSERT INTO student(sno, name, gender, age, major) VALUES
('2021001', '张三', '男', 20, '计算机科学与技术'),
('2021002', '李四', '女', 19, '软件工程'),
('2021003', '王五', '男', 21, '网络工程');