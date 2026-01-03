package dao;

import entity.User;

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
     * 验证用户凭据
     */
    boolean validateUser(String username, String password);
}