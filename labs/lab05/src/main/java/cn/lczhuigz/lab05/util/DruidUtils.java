package cn.lczhuigz.lab05.util;


import com.alibaba.druid.pool.DruidDataSourceFactory;
import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DruidUtils {

    private static final DataSource DATA_SOURCE;

    static {
        try (InputStream is = DruidUtils.class.getClassLoader()
                .getResourceAsStream("druid.properties")) {
            if (is == null) {
                throw new IllegalStateException("druid.properties 未找到");
            }
            var prop = new Properties();
            prop.load(is);
            DATA_SOURCE = DruidDataSourceFactory.createDataSource(prop);
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Druid 连接池初始化失败: " + e);
        }
    }

    private DruidUtils() {}

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }
}
