package service;

import dao.UserDao;
import dao.impl.UserDaoImpl;
import entity.User;

public class UserManager {
    private UserDao userDao;
    
    public UserManager() {
        this.userDao = new UserDaoImpl();
    }
    
    /**
     * 用户注册
     */
    public boolean registerUser(String username, String password, String role) {
        // 检查用户名是否已存在
        if (userDao.getUserByUsername(username) != null) {
            return false; // 用户名已存在
        }
        
        User user = new User(username, password, role);
        return userDao.addUser(user);
    }
    
    /**
     * 用户登录验证
     */
    public boolean authenticateUser(String username, String password) {
        return userDao.validateUser(username, password);
    }
    
    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }
    
    /**
     * 更新用户信息
     */
    public boolean updateUser(String username, String newPassword, String newRole) {
        User user = userDao.getUserByUsername(username);
        if (user != null) {
            user.setPassword(newPassword);
            user.setRole(newRole);
            return userDao.updateUser(user);
        }
        return false;
    }
    
    /**
     * 删除用户
     */
    public boolean deleteUser(String username) {
        return userDao.deleteUser(username);
    }
}