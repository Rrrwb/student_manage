package utils;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceFactory;


import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 基于 Druid 连接池的数据库工具类
 */
public class DataSourceUtil {
    private static DruidDataSource dataSource;

    static {
        try (InputStream in = DataSourceUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("未找到 db.properties 配置文件");
            }
            Properties props = new Properties();
            props.load(in);
            
            // 验证必需的配置属性是否存在（同时让 IDEA 识别这些属性的使用）
            String[] requiredProps = {
                "druid.driverClassName",
                "druid.url",
                "druid.username",
                "druid.password",
                "druid.initialSize",
                "druid.maxActive"
            };
            for (String key : requiredProps) {
                if (props.getProperty(key) == null) {
                    throw new IllegalStateException("缺少必需的配置属性: " + key);
                }
            }
            
            // 使用 Druid 连接池工厂创建数据源
            // Druid 会通过反射读取 Properties 中的所有 druid.* 属性
            dataSource = (DruidDataSource) DruidDataSourceFactory.createDataSource(props);
        } catch (Exception e) {
            throw new IllegalStateException("初始化数据库连接池失败", e);
        }
    }


    /**
     * 从 Druid 连接池获取数据库连接
     * @return 数据库连接对象
     * @throws SQLException 当获取数据库连接失败时抛出
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }


    /**
     * 关闭 Druid 连接池，释放所有连接资源
     * 在应用关闭时调用此方法以正确释放数据库连接池资源
     */
    public static void closeDataSource() {
        if (dataSource != null) {
            try {
                dataSource.close();
            } catch (Exception e) {
                System.err.println("关闭数据库连接池时发生异常: " + e.getMessage());
            }
        }
    }
}