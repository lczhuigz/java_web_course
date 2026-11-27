package cn.lczhuigz.lab06.dao;

import cn.lczhuigz.lab06.dao.impl.StudentDaoImpl;
import cn.lczhuigz.lab06.entity.Student;
import cn.lczhuigz.lab06.util.DBUtil;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentDaoImpl CRUD 集成测试")
class StudentDaoImplTest {

    private static StudentDao dao;

    @BeforeAll
    static void initDao() {
        dao = new StudentDaoImpl();
    }

    /** 每个测试前后清理测试数据，避免相互影响 */
    @BeforeEach
    @AfterEach
    void cleanTestData() throws Exception {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM student WHERE sno LIKE 'TEST%'")) {
            ps.executeUpdate();
        }
    }

    /* ============ Create ============ */
    @Test
    @DisplayName("insert：返回 1 且自增主键回填到实体")
    void testInsert() {
        Student s = new Student();
        s.setSno("TEST001");
        s.setName("测试张三");
        s.setGender("男");
        s.setAge(20);
        s.setMajor("计算机");

        int rows = dao.insert(s);

        assertEquals(1, rows);
        assertNotNull(s.getId(), "自增主键应回填");
        assertTrue(s.getId() > 0);
    }

    /* ============ Read ============ */
    @Test
    @DisplayName("findAll：应包含刚插入的测试记录")
    void testFindAll() {
        insertSample("TEST002", "A");
        insertSample("TEST003", "B");

        List<Student> list = dao.findAll();

        assertNotNull(list);
        assertTrue(list.stream().anyMatch(s -> "TEST002".equals(s.getSno())));
        assertTrue(list.stream().anyMatch(s -> "TEST003".equals(s.getSno())));
    }

    @Test
    @DisplayName("findById：命中返回实体，不命中返回 null")
    void testFindById() {
        Student s = insertSample("TEST004", "C");

        Student found = dao.findById(s.getId());
        assertNotNull(found);
        assertEquals("TEST004", found.getSno());
        assertEquals("C", found.getName());

        assertNull(dao.findById(999_999), "不存在的 id 应返回 null");
    }

    /* ============ Update ============ */
    @Test
    @DisplayName("update：修改后重查字段已更新")
    void testUpdate() {
        Student s = insertSample("TEST005", "D");
        s.setName("新名字");
        s.setAge(25);

        int rows = dao.update(s);
        assertEquals(1, rows);

        Student reloaded = dao.findById(s.getId());
        assertEquals("新名字", reloaded.getName());
        assertEquals(25, reloaded.getAge());
    }

    @Test
    @DisplayName("update：不存在的 id 返回 0")
    void testUpdateNonExist() {
        Student s = new Student();
        s.setId(999_999);
        s.setSno("TEST006");
        s.setName("X");
        s.setGender("男");
        s.setAge(20);
        s.setMajor("测试");

        assertEquals(0, dao.update(s));
    }

    /* ============ Delete ============ */
    @Test
    @DisplayName("deleteById：删除后查不到，不存在的 id 返回 0")
    void testDelete() {
        Student s = insertSample("TEST007", "E");

        assertEquals(1, dao.deleteById(s.getId()));
        assertNull(dao.findById(s.getId()));

        assertEquals(0, dao.deleteById(999_999));
    }

    /* ============ 辅助 ============ */
    private Student insertSample(String sno, String name) {
        Student s = new Student();
        s.setSno(sno);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setMajor("测试");
        dao.insert(s);
        return s;
    }
}