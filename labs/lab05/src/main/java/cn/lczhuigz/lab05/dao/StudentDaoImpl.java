package cn.lczhuigz.lab05.dao;


import cn.lczhuigz.lab05.entity.Student;
import cn.lczhuigz.lab05.util.DruidUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDaoImpl implements StudentDao {

    // ---------- 增 ----------
    @Override
    public void addStudent(Student student) throws SQLException {
        var sql = """
                INSERT INTO student (name, age, gender, major)
                VALUES (?, ?, ?, ?)
                """;
        try (var conn = DruidUtils.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender());
            ps.setString(4, student.getMajor());
            ps.executeUpdate();
        }
    }

    // ---------- 删 ----------
    @Override
    public void delStudent(int id) throws SQLException {
        var sql = "DELETE FROM student WHERE id = ?";
        try (var conn = DruidUtils.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ---------- 改 ----------
    @Override
    public void updateStudent(Student student) throws SQLException {
        var sql = """
                UPDATE student
                SET name = ?, age = ?, gender = ?, major = ?
                WHERE id = ?
                """;
        try (var conn = DruidUtils.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setInt(2, student.getAge());
            ps.setString(3, student.getGender());
            ps.setString(4, student.getMajor());
            ps.setInt(5, student.getId());
            ps.executeUpdate();
        }
    }

    // ---------- 查（按 ID） ----------
    @Override
    public Student findStudent(int id) throws SQLException {
        var sql = """
                SELECT id, name, age, gender, major
                FROM student
                WHERE id = ?
                """;
        try (var conn = DruidUtils.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (var rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // ---------- 查（全部） ----------
    @Override
    public List<Student> findAllStudents() throws SQLException {
        var sql = """
                SELECT id, name, age, gender, major
                FROM student
                """;
        var list = new ArrayList<Student>();
        try (var conn = DruidUtils.getConnection();
             var ps = conn.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("gender"),
                rs.getString("major")
        );
    }
}