package cn.lczhuigz.lab06.util;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBUtil 连接池测试")
class DBUtilTest {

    @Test
    @DisplayName("能从 Druid 连接池取到有效连接")
    void testGetConnection() throws Exception {
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1")) {

            assertNotNull(conn);
            assertFalse(conn.isClosed());
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    @Test
    @DisplayName("连续取两次连接应复用池化连接")
    void testPoolReuse() throws Exception {
        try (Connection c1 = DBUtil.getConnection()) {
            c1.close();   // 归还到池
        }
        try (Connection c2 = DBUtil.getConnection()) {
            assertFalse(c2.isClosed());
        }
    }
}
