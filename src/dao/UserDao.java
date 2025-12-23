package dao;

import entity.User;

import java.util.List;

public interface UserDao {
    /**
     * 添加用户
     */
    boolean addUser(User user);
    
    /**
     * 根据用户名查找用户
     */
    User getUserByUsername(String username);
    
    /**
     * 更新用户信息
     */
    boolean updateUser(User user);
    
    /**
     * 删除用户
     */
    boolean deleteUser(String username);
    
    /**
     * 获取所有用户
     */
    List<User> getAllUsers();
    
    /**
     * 验证用户凭据
     */
    boolean validateUser(String username, String password);
}