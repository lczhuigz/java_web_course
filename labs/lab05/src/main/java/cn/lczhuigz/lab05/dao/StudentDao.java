package cn.lczhuigz.lab05.dao;


import cn.lczhuigz.lab05.entity.Student;

import java.sql.SQLException;
import java.util.List;

public interface StudentDao {

    void addStudent(Student student) throws SQLException;

    void delStudent(int id) throws SQLException;

    void updateStudent(Student student) throws SQLException;

    Student findStudent(int id) throws SQLException;

    List<Student> findAllStudents() throws SQLException;
}