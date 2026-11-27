package cn.lczhuigz.lab06.controller;

import cn.lczhuigz.lab06.dao.StudentDao;
import cn.lczhuigz.lab06.entity.Student;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("StudentServlet Controller 单元测试")
class StudentServletTest {

    @Mock private StudentDao dao;
    @Mock private HttpServletRequest  req;
    @Mock private HttpServletResponse resp;

    private StudentServlet servlet;
    private StringWriter   body;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new StudentServlet(dao);          // 注入 mock DAO
        body    = new StringWriter();
        when(resp.getWriter()).thenReturn(new PrintWriter(body));
    }

    /* ---------- 查列表 ---------- */
    @Test
    @DisplayName("GET action=list → 返回 code=200 并包含学生数据")
    void testList() throws Exception {
        when(req.getParameter("action")).thenReturn("list");
        when(dao.findAll()).thenReturn(List.of(
                student(1, "S1"), student(2, "S2")));

        servlet.doGet(req, resp);

        String json = body.toString();
        assertTrue(json.contains("\"code\":200"), json);
        assertTrue(json.contains("S1"), json);
        assertTrue(json.contains("S2"), json);
        verify(dao).findAll();
    }

    /* ---------- 添加 ---------- */
    @Test
    @DisplayName("POST action=add → 校验通过并调用 insert")
    void testAdd() throws Exception {
        when(req.getParameter("action")).thenReturn("add");
        when(req.getParameter("sno")).thenReturn("T001");
        when(req.getParameter("name")).thenReturn("张三");
        when(req.getParameter("gender")).thenReturn("男");
        when(req.getParameter("age")).thenReturn("20");
        when(req.getParameter("major")).thenReturn("计算机");
        when(dao.insert(any(Student.class))).thenReturn(1);

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":200"), body.toString());
        verify(dao).insert(any(Student.class));
    }

    @Test
    @DisplayName("POST action=add 缺少学号 → code=400，不调用 insert")
    void testAddMissingSno() throws Exception {
        when(req.getParameter("action")).thenReturn("add");
        when(req.getParameter("sno")).thenReturn("");
        when(req.getParameter("name")).thenReturn("张三");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":400"), body.toString());
        verify(dao, never()).insert(any(Student.class));
    }

    /* ---------- 删除 ---------- */
    @Test
    @DisplayName("POST action=delete → 调用 deleteById 并返回 200")
    void testDelete() throws Exception {
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(dao.deleteById(1)).thenReturn(1);

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":200"), body.toString());
        verify(dao).deleteById(1);
    }

    @Test
    @DisplayName("POST action=delete 删除不存在 → code=404")
    void testDeleteNonExist() throws Exception {
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("999");
        when(dao.deleteById(999)).thenReturn(0);

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":404"), body.toString());
    }

    /* ---------- 修改 ---------- */
    @Test
    @DisplayName("POST action=update → 调用 update 并返回 200")
    void testUpdate() throws Exception {
        when(req.getParameter("action")).thenReturn("update");
        when(req.getParameter("id")).thenReturn("5");
        when(req.getParameter("sno")).thenReturn("T005");
        when(req.getParameter("name")).thenReturn("李四");
        when(req.getParameter("gender")).thenReturn("女");
        when(req.getParameter("age")).thenReturn("21");
        when(req.getParameter("major")).thenReturn("软件");
        when(dao.update(any(Student.class))).thenReturn(1);

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":200"), body.toString());
        verify(dao).update(any(Student.class));
    }

    /* ---------- 参数错误 ---------- */
    @Test
    @DisplayName("POST 未知 action → code=400")
    void testUnknownAction() throws Exception {
        when(req.getParameter("action")).thenReturn("xxx");

        servlet.doPost(req, resp);

        assertTrue(body.toString().contains("\"code\":400"), body.toString());
    }

    /* ---------- 辅助 ---------- */
    private Student student(int id, String name) {
        Student s = new Student();
        s.setId(id);
        s.setSno("S" + id);
        s.setName(name);
        s.setGender("男");
        s.setAge(20);
        s.setMajor("测试");
        return s;
    }
}