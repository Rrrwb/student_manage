package main;

import gui.LoginFrame;
import gui.MainFrame;
import service.ExcelManager;
import service.ScoreManager;
import service.StudentManager;
import utils.DbUtil;

import javax.swing.*;

public class MainSystem {
    private static final ScoreManager scoreManager = new ScoreManager();
    private static final StudentManager studentManager = new StudentManager();
    private static final ExcelManager excelManager = new ExcelManager(studentManager, scoreManager);

    public static void main(String[] args) {
        // 启动登录界面
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
    
    // 供登录成功后调用的主系统启动方法
    public static void startMainSystem() {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(scoreManager, studentManager, excelManager);
            mainFrame.setVisible(true);
        });
    }
}