package cn.lczhuigz.lab06.util;

import com.alibaba.druid.pool.DruidDataSource;
import org.yaml.snakeyaml.Yaml;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

/**
 * 从 classpath 的 db.yml 读取配置，构建 Druid 连接池
 */
public final class DBUtil {

    private static final DruidDataSource DS;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.yml")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下找不到 db.yml");
            }

            Map<String, Object> root = new Yaml().load(in);
            @SuppressWarnings("unchecked")
            Map<String, Object> cfg = (Map<String, Object>) root.get("datasource");

            String host     = str(cfg.getOrDefault("host", "localhost"));
            String port     = str(cfg.getOrDefault("port", 3306));
            String database = str(cfg.get("database"));
            String params   = str(cfg.getOrDefault("params", ""));

            String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                    + (params.isEmpty() ? "" : "?" + params);

            DruidDataSource ds = new DruidDataSource();
            ds.setUrl(url);
            ds.setUsername(str(cfg.get("username")));
            ds.setPassword(str(cfg.get("password")));
            ds.setDriverClassName(str(cfg.getOrDefault("driver", "com.mysql.cj.jdbc.Driver")));

            // 连接池参数（yml 中没有就用默认值）
            ds.setInitialSize (intVal(cfg.get("initial-size"), 5));
            ds.setMaxActive   (intVal(cfg.get("max-active"),  20));
            ds.setMinIdle     (intVal(cfg.get("min-idle"),    5));
            ds.setMaxWait     (intVal(cfg.get("max-wait"),    3000));
            ds.setValidationQuery(str(cfg.getOrDefault("validation-query", "SELECT 1")));
            ds.setTestWhileIdle(boolVal(cfg.get("test-while-idle"), true));
            ds.setTestOnBorrow (boolVal(cfg.get("test-on-borrow"),  false));
            ds.setTestOnReturn (boolVal(cfg.get("test-on-return"),  false));

            ds.init();   // 初始化连接池（校验配置、建立初始连接）
            DS = ds;
        } catch (Exception e) {
            throw new ExceptionInInitializerError("数据库连接池初始化失败: " + e.getMessage());
        }
    }

    private DBUtil() {}

    /** 供 commons-dbutils 的 QueryRunner 使用 */
    public static DataSource getDataSource() {
        return DS;
    }

    /** 保留原方法，按需手动取连接（一般无需调用） */
    public static Connection getConnection() throws SQLException {
        return DS.getConnection();
    }

    /* ---------- 类型转换小工具 ---------- */
    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static int intVal(Object o, int def) {
        if (o == null) return def;
        try { return Integer.parseInt(String.valueOf(o)); }
        catch (NumberFormatException e) { return def; }
    }

    private static boolean boolVal(Object o, boolean def) {
        if (o == null) return def;
        return Boolean.parseBoolean(String.valueOf(o));
    }
}