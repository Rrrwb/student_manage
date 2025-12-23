package gui;

import service.ExcelManager;
import service.ScoreManager;
import service.StudentManager;
import utils.DbUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 学生管理系统主窗口
 */
public class MainFrame extends JFrame {
    private final ScoreManager scoreManager;
    private final StudentManager studentManager;
    private final ExcelManager excelManager;
    
    // 主面板
    private JPanel mainPanel;
    private CardLayout cardLayout;
    
    // 各功能面板
    private StudentPanel studentPanel;
    private ScorePanel scorePanel;
    private StatisticsPanel statisticsPanel;
    private DataPanel dataPanel;
    
    // 菜单组件
    private JMenuBar menuBar;
    private JMenu helpMenu;
    private JLabel statusLabel; // 状态栏标签
    
    /**
     * 构造函数
     */
    public MainFrame(ScoreManager scoreManager, StudentManager studentManager, ExcelManager excelManager) {
        this.scoreManager = scoreManager;
        this.studentManager = studentManager;
        this.excelManager = excelManager;
        
        initUI();
    }
    
    /**
     * 初始化UI
     */
    private void initUI() {
        // 设置窗口基本属性
        setTitle("学生管理软件 - v1.0");
        setSize(1000, 700);
        // 设置窗口居中显示
        setLocationRelativeTo(null);
        // 设置窗口关闭操作，取消默认关闭行为
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        
        // 设置窗口图标 - 从resources目录加载
        try {
            // 从类路径根目录加载图标
            java.net.URL imageURL = MainFrame.class.getClassLoader().getResource("icon.png");
            if (imageURL != null) {
                ImageIcon icon = new ImageIcon(imageURL);
                setIconImage(icon.getImage());
            } else {
                System.out.println("图标文件未找到: icon.png");
            }
        } catch (Exception e) {
            System.out.println("加载窗口图标失败: " + e.getMessage());
        }
        
        // 初始化各功能面板，传递其他面板的引用以支持跨面板刷新
        studentPanel = new StudentPanel(studentManager, null, excelManager);
        scorePanel = new ScorePanel(scoreManager, studentManager, excelManager, studentPanel);
        statisticsPanel = new StatisticsPanel(scoreManager, studentManager);
        // 创建数据面板，传递其他面板的引用以支持刷新功能
        dataPanel = new DataPanel(excelManager, scoreManager, studentManager, scorePanel, studentPanel, statisticsPanel);
        
        // 设置面板间的引用关系
        studentPanel.setScorePanel(scorePanel);
        
        // 重新创建数据面板，确保所有引用都已设置
        dataPanel = new DataPanel(excelManager, scoreManager, studentManager, scorePanel, studentPanel, statisticsPanel);
        
        // 添加面板到主面板
        mainPanel = new JPanel(new CardLayout());
        cardLayout = (CardLayout) mainPanel.getLayout();
        mainPanel.add(studentPanel, "student");
        mainPanel.add(scorePanel, "score");
        mainPanel.add(statisticsPanel, "statistics");
        mainPanel.add(dataPanel, "data");
        
        // 创建侧边栏导航
        JPanel sidebarPanel = createSidebar();
        
        // 使用分割面板组合侧边栏和主内容区
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                sidebarPanel,
                mainPanel
        );
        splitPane.setDividerLocation(200);
        splitPane.setDividerSize(5);
        splitPane.setOneTouchExpandable(true);
        
        // 创建菜单栏
        createMenuBar();
        
        // 创建状态栏
        JPanel statusBar = createStatusBar();
        
        // 添加组件到窗口
        add(splitPane, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        
        // 应用主题
        ThemeManager.applyThemeRecursively(this);
        
        // 显示默认面板
        cardLayout.show(mainPanel, "student");
        
        // 启动定时更新状态栏
        startStatusUpdate();
        
        // 添加窗口关闭事件监听器
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "是否要退出系统？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION);
                
                if (option == JOptionPane.YES_OPTION) {
                    // 关闭数据库连接池
                    DbUtil.closeDataSource();
                    System.out.println("数据库连接池已关闭");
                    System.exit(0);
                }
            }
        });
    }
    
    /**
     * 创建侧边栏导航
     */
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEtchedBorder());
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 5, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建导航按钮
        JButton studentBtn = createNavButton("学生信息管理", "student");
        JButton scoreBtn = createNavButton("成绩管理", "score");
        JButton statisticsBtn = createNavButton("统计分析", "statistics");
        JButton dataBtn = createNavButton("数据管理", "data");
        JButton exitBtn = new JButton("退出系统");
        
        // 退出按钮事件
        exitBtn.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                    MainFrame.this,
                    "是否要退出系统？",
                    "退出确认",
                    JOptionPane.YES_NO_OPTION);
            
            if (option == JOptionPane.YES_OPTION) {
                // 关闭数据库连接池
                DbUtil.closeDataSource();
                System.out.println("数据库连接池已关闭");
                System.exit(0);
            }
        });
        
        // 添加按钮到面板
        buttonPanel.add(studentBtn);
        buttonPanel.add(scoreBtn);
        buttonPanel.add(statisticsBtn);
        buttonPanel.add(dataBtn);
        buttonPanel.add(exitBtn);
        
        sidebar.add(buttonPanel, BorderLayout.CENTER);
        
        return sidebar;
    }
    
    /**
     * 创建导航按钮
     */
    private JButton createNavButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.addActionListener(e -> cardLayout.show(mainPanel, panelName));
        ThemeManager.applyTheme(button);
        return button;
    }
    
    /**
     * 创建菜单栏
     */
    private void createMenuBar() {
        menuBar = new JMenuBar();

        // 帮助菜单
        helpMenu = new JMenu("帮助");
        helpMenu.setForeground(Color.WHITE);
        helpMenu.setFont(ThemeManager.NORMAL_FONT);
        
        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.setFont(ThemeManager.NORMAL_FONT);
        
        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "学生管理系统 v1.0\n" +
                            "功能增强版\n" +
                            "Copyright © 2025\n" +
                            "新增功能：\n" +
                            "- 学生信息搜索与导出\n" +
                            "- 成绩管理搜索与导出\n" +
                            "- 数据可视化图表\n" +
                            "- 状态栏实时信息",
                    "关于",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        
        helpMenu.add(aboutItem);
        
        // 添加菜单到菜单栏
        menuBar.add(helpMenu);
        
        // 设置菜单栏
        setJMenuBar(menuBar);
    }

    /**
     * 创建状态栏
     */
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        statusBar.setBackground(ThemeManager.PRIMARY_COLOR);
        
        statusLabel = new JLabel("学生管理系统 - 就绪");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(ThemeManager.SMALL_FONT);
        
        JLabel versionLabel = new JLabel("版本 2.0");
        versionLabel.setForeground(Color.WHITE);
        versionLabel.setFont(ThemeManager.SMALL_FONT);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(versionLabel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    /**
     * 更新状态栏信息
     */
    private void updateStatus(String message) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        statusLabel.setText("学生管理系统 - " + message + " - " + now.format(formatter));
    }
    
    /**
     * 启动状态栏定时更新
     */
    private void startStatusUpdate() {
        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            // 更新学生和成绩数量信息
            int studentCount = studentManager.getStudentMap().size();
            int scoreCount = scoreManager.getScores().size();
            updateStatus("学生: " + studentCount + "人, 成绩: " + scoreCount + "条记录");
        });
        timer.start();
    }
}