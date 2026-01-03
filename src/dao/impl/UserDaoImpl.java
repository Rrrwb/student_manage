package dao.impl;

import dao.UserDao;
import entity.User;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanHandler;
import utils.DataSourceUtil;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 用户数据访问对象实现类
 * 使用 DbUtils 进行数据库操作
 */
public class UserDaoImpl implements UserDao {
    // 使用DbUtils的QueryRunner进行数据库操作
    private final QueryRunner runner = new QueryRunner();

    /**
     * 添加用户
     */
    @Override
    public boolean addUser(User user) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DataSourceUtil.getConnection()) {
            int rowsAffected = runner.update(conn, sql,
                    user.getUsername(),
                    user.getPassword(), // 在实际应用中应该加密密码
                    user.getRole());
            return rowsAffected > 0;
        } catch (SQLException e) {
            throw new RuntimeException("添加用户失败", e);
        }
    }

    /**
     * 根据用户名获取用户信息
     */
    @Override
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DataSourceUtil.getConnection()) {
            return runner.query(conn, sql, new BeanHandler<>(User.class), username);
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败", e);
        }
    }

    /**
     * 验证用户凭据
     */
    @Override
    public boolean validateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DataSourceUtil.getConnection()) {
            User user = runner.query(conn, sql, new BeanHandler<>(User.class), username, password);
            return user != null;
        } catch (SQLException e) {
            throw new RuntimeException("验证用户失败", e);
        }
    }
}
