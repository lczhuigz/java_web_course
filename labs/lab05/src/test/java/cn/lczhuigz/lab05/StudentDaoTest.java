package cn.lczhuigz.lab05;


import cn.lczhuigz.lab05.dao.StudentDao;
import cn.lczhuigz.lab05.dao.StudentDaoImpl;
import cn.lczhuigz.lab05.entity.Student;
import org.junit.Test;

import java.sql.SQLException;

import static org.junit.Assert.*;

public class StudentDaoTest {

    private final StudentDao dao = new StudentDaoImpl();

    @Test
    public void testAddStudent() throws SQLException {
        dao.addStudent(new Student("张三", 20, "男", "软件工程"));

        var list = dao.findAllStudents();
        assertFalse("插入后应有学生记录", list.isEmpty());

        var last = list.get(list.size() - 1);
        assertEquals("张三", last.getName());
        assertEquals(Integer.valueOf(20), last.getAge());
        System.out.println("【添加测试通过】" + last);
    }

    @Test
    public void testUpdateStudent() throws SQLException {
        dao.addStudent(new Student("李四", 21, "女", "计算机科学与技术"));
        var list = dao.findAllStudents();
        var last = list.get(list.size() - 1);

        last.setAge(22);
        last.setMajor("人工智能");
        dao.updateStudent(last);

        var updated = dao.findStudent(last.getId());
        assertNotNull(updated);
        assertEquals(Integer.valueOf(22), updated.getAge());
        assertEquals("人工智能", updated.getMajor());
        System.out.println("【修改测试通过】" + updated);
    }

    @Test
    public void testFindStudent() throws SQLException {
        dao.addStudent(new Student("王五", 19, "男", "数据科学"));
        var list = dao.findAllStudents();
        var last = list.get(list.size() - 1);

        var found = dao.findStudent(last.getId());
        assertNotNull("根据 ID 应能查到学生", found);
        assertEquals("王五", found.getName());
        System.out.println("【查询测试通过】" + found);
    }

    @Test
    public void testDelStudent() throws SQLException {
        dao.addStudent(new Student("赵六", 23, "女", "电子信息"));
        var list = dao.findAllStudents();
        int id = list.get(list.size() - 1).getId();

        dao.delStudent(id);

        assertNull("删除后根据 ID 查询应为 null", dao.findStudent(id));
        System.out.println("【删除测试通过】已删除 id=" + id);
    }
}