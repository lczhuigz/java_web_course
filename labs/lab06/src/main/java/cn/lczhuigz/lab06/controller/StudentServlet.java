package cn.lczhuigz.lab06.controller;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import cn.lczhuigz.lab06.dao.StudentDao;
import cn.lczhuigz.lab06.dao.impl.StudentDaoImpl;
import cn.lczhuigz.lab06.entity.Student;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/student")
public class StudentServlet extends HttpServlet {

    private final StudentDao dao;

    /** 生产环境走这个构造器 */
    public StudentServlet() {
        this(new StudentDaoImpl());
    }

    /** 测试用：注入 mock DAO */
    StudentServlet(StudentDao dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String action = req.getParameter("action");
            if (action == null || action.isEmpty() || "list".equals(action)) {
                writeJson(resp, result(200, "success", dao.findAll()));
            } else if ("get".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Student s = dao.findById(id);
                writeJson(resp, s == null
                        ? result(404, "学生不存在", null)
                        : result(200, "success", s));
            } else {
                writeJson(resp, result(400, "不支持的操作: " + action, null));
            }
        } catch (Exception e) {
            writeJson(resp, result(500, "服务器异常: " + e.getMessage(), null));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            switch (action == null ? "" : action) {
                case "add"    -> add(req, resp);
                case "update" -> update(req, resp);
                case "delete" -> delete(req, resp);
                default       -> writeJson(resp, result(400, "不支持的操作: " + action, null));
            }
        } catch (NumberFormatException e) {
            writeJson(resp, result(400, "参数格式错误", null));
        } catch (Exception e) {
            writeJson(resp, result(500, "服务器异常: " + e.getMessage(), null));
        }
    }

    /* ---------- 增 ---------- */
    private void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student s = readStudent(req);
        if (s.getSno() == null || s.getSno().isBlank()
                || s.getName() == null || s.getName().isBlank()) {
            writeJson(resp, result(400, "学号和姓名不能为空", null));
            return;
        }
        int rows = dao.insert(s);
        writeJson(resp, rows > 0 ? result(200, "添加成功", s) : result(500, "添加失败", null));
    }

    /* ---------- 改 ---------- */
    private void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student s = readStudent(req);
        s.setId(Integer.parseInt(req.getParameter("id")));
        int rows = dao.update(s);
        writeJson(resp, rows > 0 ? result(200, "修改成功", s) : result(404, "学生不存在", null));
    }

    /* ---------- 删 ---------- */
    private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        int rows = dao.deleteById(id);
        writeJson(resp, rows > 0 ? result(200, "删除成功", null) : result(404, "学生不存在", null));
    }

    /* ---------- 工具方法 ---------- */
    private Student readStudent(HttpServletRequest req) {
        Student s = new Student();
        s.setSno(trim(req.getParameter("sno")));
        s.setName(trim(req.getParameter("name")));
        s.setGender(trim(req.getParameter("gender")));
        s.setMajor(trim(req.getParameter("major")));
        String age = req.getParameter("age");
        s.setAge(age == null || age.isBlank() ? 0 : Integer.parseInt(age));
        return s;
    }

    private String trim(String v) { return v == null ? null : v.trim(); }

    private Map<String, Object> result(int code, String msg, Object data) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("code", code);
        map.put("msg",  msg);
        map.put("data", data);
        return map;
    }

    private void writeJson(HttpServletResponse resp, Map<String, Object> data) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        // WriteMapNullValue：data 为 null 时也输出 "data":null，保证响应结构稳定
        resp.getWriter().write(JSON.toJSONString(data, JSONWriter.Feature.WriteMapNullValue));
    }
}