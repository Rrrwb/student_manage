package gui;

import service.ExcelManager;
import service.ScoreManager;
import service.StudentManager;

import javax.swing.*;
import java.awt.*;

/**
 * 数据管理面板
 */
public class DataPanel extends JPanel {
    private final ScoreManager scoreManager;
    private final StudentManager studentManager;
    private final ExcelManager excelManager; // 添加 Excel 管理器
    
    // 引用其他面板以在导入数据后刷新它们
    private ScorePanel scorePanel;
    private StudentPanel studentPanel;
    private StatisticsPanel statisticsPanel;
    
    // UI组件
    private JButton exportStudentButton, exportScoreButton;
    private JButton importStudentExcelButton, importScoreExcelButton;
    private JTextArea logArea;
    
    /**
     * 构造函数
     */
    public DataPanel(ExcelManager excelManager, ScoreManager scoreManager, StudentManager studentManager) {
        this.scoreManager = scoreManager;
        this.studentManager = studentManager;
        this.excelManager = excelManager;
        initUI();
    }
    
    /**
     * 带有其他面板引用的构造函数，用于刷新功能
     */
    public DataPanel(ExcelManager excelManager, ScoreManager scoreManager, StudentManager studentManager, 
                     ScorePanel scorePanel, StudentPanel studentPanel, StatisticsPanel statisticsPanel) {
        this.scoreManager = scoreManager;
        this.studentManager = studentManager;
        this.scorePanel = scorePanel;
        this.studentPanel = studentPanel;
        this.statisticsPanel = statisticsPanel;
        this.excelManager = excelManager;
        initUI();
    }
    
    /**
     * 初始化UI
     */
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建按钮面板
        JPanel buttonPanel = createButtonPanel();
        
        // 创建日志面板
        JPanel logPanel = createLogPanel();
        
        // 添加组件到面板
        add(buttonPanel, BorderLayout.NORTH);
        add(logPanel, BorderLayout.CENTER);
    }
    
    /**
     * 创建按钮面板
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("数据操作"));
        
        // 创建按钮
        exportStudentButton = new JButton("导出学生到Excel");
        exportScoreButton = new JButton("导出成绩到Excel");
        importStudentExcelButton = new JButton("从Excel导入学生");
        importScoreExcelButton = new JButton("从Excel导入成绩");
        JButton clearLogButton = new JButton("清空日志");
        
        // 添加按钮事件
        exportStudentButton.addActionListener(e -> exportStudentsToExcel());
        exportScoreButton.addActionListener(e -> exportScoresToExcel());
        importStudentExcelButton.addActionListener(e -> importStudentFromExcel());
        importScoreExcelButton.addActionListener(e -> importScoreFromExcel());
        clearLogButton.addActionListener(e -> logArea.setText(""));
        
        // 添加按钮到面板
        panel.add(exportStudentButton);
        panel.add(exportScoreButton);
        panel.add(importStudentExcelButton);
        panel.add(importScoreExcelButton);
        panel.add(clearLogButton);
        
        return panel;
    }
    
    /**
     * 创建日志面板
     */
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("操作日志"));
        
        // 创建日志文本区域
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        // 添加滚动条
        JScrollPane scrollPane = new JScrollPane(logArea);
        
        // 添加组件到面板
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * 从 Excel 导入学生数据
     */
    private void importStudentFromExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择 Excel 文件导入学生数据");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel 文件 (*.xlsx)", "xlsx"));
        
        int userSelection = fileChooser.showOpenDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            try {
                int importedCount = excelManager.importStudentsFromExcel(filePath);
                appendLog("从 Excel 导入学生数据完成，成功导入 " + importedCount + " 条记录。");
                
                // 刷新其他面板以显示最新数据
                refreshOtherPanels();
                
                JOptionPane.showMessageDialog(this, 
                    "学生数据导入完成，成功导入 " + importedCount + " 条记录。\n其他面板已自动刷新。", 
                    "导入成功", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                appendLog("错误: 从 Excel 导入学生数据失败 - " + e.getMessage());
                JOptionPane.showMessageDialog(this, "从 Excel 导入学生数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 从 Excel 导入成绩数据
     */
    private void importScoreFromExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择 Excel 文件导入成绩数据");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel 文件 (*.xlsx)", "xlsx"));
        
        int userSelection = fileChooser.showOpenDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            try {
                int importedCount = excelManager.importScoresFromExcel(filePath);
                appendLog("从 Excel 导入成绩数据完成，成功导入 " + importedCount + " 条记录。");
                
                // 刷新其他面板以显示最新数据
                refreshOtherPanels();
                
                JOptionPane.showMessageDialog(this, 
                    "成绩数据导入完成，成功导入 " + importedCount + " 条记录。\n其他面板已自动刷新。", 
                    "导入成功", 
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                appendLog("错误: 从 Excel 导入成绩数据失败 - " + e.getMessage());
                JOptionPane.showMessageDialog(this, "从 Excel 导入成绩数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 刷新其他面板以显示最新数据
     */
    private void refreshOtherPanels() {
        if (studentPanel != null) {
            studentPanel.refreshData();
        }
        
        if (scorePanel != null) {
            scorePanel.refreshData();
        }
        
        if (statisticsPanel != null) {
            statisticsPanel.refreshData();
        }
    }
    
    /**
     * 导出学生数据到 Excel
     */
    private void exportStudentsToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出学生数据到 Excel");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel 文件 (*.xlsx)", "xlsx"));
        fileChooser.setSelectedFile(new java.io.File("students_export.xlsx"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = ensureXlsxSuffix(fileChooser.getSelectedFile().getAbsolutePath());
            try {
                excelManager.exportStudentsToExcel(filePath);
                appendLog("学生数据已导出到: " + filePath);
                JOptionPane.showMessageDialog(this, "学生数据导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                appendLog("错误: 导出学生数据失败 - " + e.getMessage());
                JOptionPane.showMessageDialog(this, "导出学生数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 导出成绩数据到 Excel
     */
    private void exportScoresToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("导出成绩数据到 Excel");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Excel 文件 (*.xlsx)", "xlsx"));
        fileChooser.setSelectedFile(new java.io.File("scores_export.xlsx"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = ensureXlsxSuffix(fileChooser.getSelectedFile().getAbsolutePath());
            try {
                excelManager.exportScoresToExcel(filePath);
                appendLog("成绩数据已导出到: " + filePath);
                JOptionPane.showMessageDialog(this, "成绩数据导出成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                appendLog("错误: 导出成绩数据失败 - " + e.getMessage());
                JOptionPane.showMessageDialog(this, "导出成绩数据失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * 添加日志
     */
    private void appendLog(String message) {
        logArea.append(message + "\n");
        // 滚动到最后一行
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private String ensureXlsxSuffix(String path) {
        return path.toLowerCase().endsWith(".xlsx") ? path : path + ".xlsx";
    }
}