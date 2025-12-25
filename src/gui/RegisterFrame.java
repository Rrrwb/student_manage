package gui;

import service.UserManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private UserManager userManager;
    
    public RegisterFrame() {
        this.userManager = new UserManager();
        initializeComponents();
    }
    
    private void initializeComponents() {
        setTitle("用户注册");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        
        // 添加窗口关闭事件监听器
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                // 直接关闭窗口，返回登录界面
                openLoginFrame();
            }
        });
        
        // 设置窗口图标
        try {
            // 从类路径根目录加载图标
            java.net.URL imageURL = RegisterFrame.class.getClassLoader().getResource("icon.png");
            if (imageURL != null) {
                ImageIcon icon = new ImageIcon(imageURL);
                setIconImage(icon.getImage());
            } else {
                System.out.println("注册窗口图标文件未找到: icon.png");
            }
        } catch (Exception e) {
            System.out.println("加载注册窗口图标失败: " + e.getMessage());
        }
        
        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 标题面板
        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("用户注册");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titlePanel.add(titleLabel);
        
        // 输入面板
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // 用户名
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("用户名:"), gbc);
        
        gbc.gridx = 1;
        usernameField = new JTextField(15);
        usernameField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    passwordField.requestFocus();
                }
            }
        });
        inputPanel.add(usernameField, gbc);
        
        // 密码
        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("密码:"), gbc);
        
        gbc.gridx = 1;
        passwordField = new JPasswordField(15);
        passwordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    confirmPasswordField.requestFocus();
                }
            }
        });
        inputPanel.add(passwordField, gbc);
        
        // 确认密码
        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("确认密码:"), gbc);
        
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(15);
        confirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    roleComboBox.requestFocus();
                }
            }
        });
        inputPanel.add(confirmPasswordField, gbc);
        
        // 角色
        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("角色:"), gbc);
        
        gbc.gridx = 1;
        String[] roles = {"admin", "teacher", "student"};
        roleComboBox = new JComboBox<>(roles);
        inputPanel.add(roleComboBox, gbc);
        
        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton registerButton = new JButton("注册");
        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRegister();
            }
        });
        
        JButton backButton = new JButton("返回登录");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openLoginFrame();
            }
        });
        
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        
        // 添加组件到主面板
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 添加主面板到窗口
        add(mainPanel);
    }

    /**
     * 执行注册操作
     */
    private void performRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();
        
        // 验证输入
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请填写所有字段！", "注册失败", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 密码一致性
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致！", "注册失败", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return;
        }

        // 密码长度
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "密码长度至少为6位！", "注册失败", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            confirmPasswordField.setText("");
            passwordField.requestFocus();
            return;
        }
        
        // 注册用户
        if (userManager.registerUser(username, password, role)) {
            JOptionPane.showMessageDialog(this, "注册成功！", "注册成功", JOptionPane.INFORMATION_MESSAGE);
            openLoginFrame();
        } else {
            JOptionPane.showMessageDialog(this, "用户名已存在或注册失败！", "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 打开登录界面
     */
    private void openLoginFrame() {
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
        dispose();
    }

    /**
     * 主函数
     * @param args
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new RegisterFrame().setVisible(true);
        });
    }
}