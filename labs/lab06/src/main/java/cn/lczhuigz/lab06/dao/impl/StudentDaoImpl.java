package cn.lczhuigz.lab06.dao.impl;


import cn.lczhuigz.lab06.dao.StudentDao;
import cn.lczhuigz.lab06.entity.Student;
import cn.lczhuigz.lab06.util.DBUtil;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.SQLException;
import java.util.List;

/**
 * 使用 commons-dbutils 的 QueryRunner 完成 CRUD：
 *  - 不再手写 Connection / PreparedStatement / ResultSet 关闭
 *  - 结果集自动映射为 JavaBean
 */
public class StudentDaoImpl implements StudentDao {

    /** QueryRunner 线程安全，可复用；构造时传入 Druid 数据源 */
    private static final QueryRunner QR = new QueryRunner(DBUtil.getDataSource());

    private static final String COLUMNS = "id, sno, name, gender, age, major";

    /* ---------- 查全部：BeanListHandler 自动映射 List<Student> ---------- */
    @Override
    public List<Student> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM student ORDER BY id";
        try {
            return QR.query(sql, new BeanListHandler<>(Student.class));
        } catch (SQLException e) {
            throw new RuntimeException("查询学生列表失败", e);
        }
    }

    /* ---------- 按 id 查：BeanHandler 映射单个 Student ---------- */
    @Override
    public Student findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM student WHERE id = ?";
        try {
            return QR.query(sql, new BeanHandler<>(Student.class), id);
        } catch (SQLException e) {
            throw new RuntimeException("按 id 查询失败", e);
        }
    }

    /* ---------- 增：insert() 返回自增主键 ---------- */
    @Override
    public int insert(Student s) {
        String sql = "INSERT INTO student(sno, name, gender, age, major) VALUES (?, ?, ?, ?, ?)";
        try {
            Number key = QR.insert(sql, new ScalarHandler<>()
                    , s.getSno()
                    , s.getName()
                    , s.getGender()
                    , s.getAge() == null ? 0 : s.getAge()
                    , s.getMajor());
            if (key != null) {
                s.setId(key.intValue());
                return 1;
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("添加学生失败", e);
        }
    }

    /* ---------- 改：update() 返回受影响行数 ---------- */
    @Override
    public int update(Student s) {
        String sql = "UPDATE student SET sno = ?, name = ?, gender = ?, age = ?, major = ? WHERE id = ?";
        try {
            return QR.update(sql
                    , s.getSno()
                    , s.getName()
                    , s.getGender()
                    , s.getAge() == null ? 0 : s.getAge()
                    , s.getMajor()
                    , s.getId());
        } catch (SQLException e) {
            throw new RuntimeException("修改学生失败", e);
        }
    }

    /* ---------- 删 ---------- */
    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM student WHERE id = ?";
        try {
            return QR.update(sql, id);
        } catch (SQLException e) {
            throw new RuntimeException("删除学生失败", e);
        }
    }
}