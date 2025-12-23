package gui;

import entity.Score;
import entity.Student;
import service.ScoreAnalysis;
import service.ScoreManager;
import service.StudentManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.BasicStroke;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 统计分析面板
 */
public class StatisticsPanel extends JPanel {
    private final ScoreManager scoreManager;
    private final StudentManager studentManager;
    
    // UI组件
    private JTable rankingTable;
    private DefaultTableModel rankingTableModel;
    private JPanel averagePanel;
    private JPanel distributionPanel;
    private JTabbedPane tabbedPane;
    private JPanel chartPanel; // 新增图表面板
    private JButton refreshButton;
    
    /**
     * 构造函数
     */
    public StatisticsPanel(ScoreManager scoreManager, StudentManager studentManager) {
        this.scoreManager = scoreManager;
        this.studentManager = studentManager;
        initUI();
    }
    
    /**
     * 初始化UI
     */
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 顶部刷新按钮
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        refreshButton = new JButton("刷新数据");
        refreshButton.addActionListener(e -> refreshData());
        topBar.add(refreshButton);
        add(topBar, BorderLayout.NORTH);
        
        // 创建选项卡面板
        tabbedPane = new JTabbedPane();
        
        // 创建平均分面板
        averagePanel = createAveragePanel();
        
        // 创建排名面板
        JPanel rankingPanel = createRankingPanel();
        
        // 创建分布分析面板
        distributionPanel = createDistributionPanel();
        
        // 创建图表面板
        chartPanel = createChartPanel();
        
        // 添加选项卡
        tabbedPane.addTab("班级平均分", averagePanel);
        tabbedPane.addTab("成绩排名", rankingPanel);
        tabbedPane.addTab("成绩分布", distributionPanel);
        tabbedPane.addTab("成绩图表", chartPanel);
        
        // 添加组件到面板
        add(tabbedPane, BorderLayout.CENTER);
        
        // 刷新数据
        refreshData();
    }
    
    /**
     * 创建平均分面板
     */
    private JPanel createAveragePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 将在refreshData中填充内容
        return panel;
    }
    
    /**
     * 创建排名面板
     */
    private JPanel createRankingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 表格列名
        String[] columnNames = {"排名", "学号", "姓名", "语文", "数学", "英语", "总分"};
        
        // 创建表格模型
        rankingTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 设置表格不可编辑
            }
        };
        
        // 创建表格
        rankingTable = new JTable(rankingTableModel);
        rankingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rankingTable.getTableHeader().setReorderingAllowed(false);
        ThemeManager.styleTableHeader(rankingTable);
        
        // 添加表格到面板
        panel.add(new JScrollPane(rankingTable), BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * 创建分布分析面板
     */
    private JPanel createDistributionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // 将在refreshData中填充内容
        return panel;
    }
    
    /**
     * 创建图表面板
     */
    private JPanel createChartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 添加说明标签
        JLabel infoLabel = new JLabel("成绩分布图表", JLabel.CENTER);
        infoLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        panel.add(infoLabel, BorderLayout.NORTH);
        
        // 创建图表显示面板
        JPanel chartDisplayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawChart(g);
            }
        };
        chartDisplayPanel.setBackground(Color.WHITE);
        panel.add(new JScrollPane(chartDisplayPanel), BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * 绘制图表
     */
    private void drawChart(Graphics g) {
        if (scoreManager.getScores().isEmpty()) {
            // 显示"暂无数据"消息
            g.setColor(Color.GRAY);
            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            FontMetrics fm = g.getFontMetrics();
            String msg = "暂无数据";
            int msgWidth = fm.stringWidth(msg);
            int x = (getWidth() - msgWidth) / 2;
            int y = getHeight() / 2;
            g.drawString(msg, x, y);
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        ScoreAnalysis scoreAnalysis = new ScoreAnalysis(scoreManager.getScores());

        double chineseAvg = scoreAnalysis.averageChinese();
        double mathAvg = scoreAnalysis.averageMath();
        double englishAvg = scoreAnalysis.averageEnglish();
        double overall = scoreAnalysis.averageOverall();

        double maxValue = Math.max(100, Math.max(chineseAvg, Math.max(mathAvg, englishAvg)) + 5);

        int startX = 80;
        int startY = getHeight() - 80;
        int chartWidth = getWidth() - 140;
        int chartHeight = getHeight() - 140;
        int barWidth = Math.max(40, chartWidth / 6);
        int barGap = barWidth / 2;

        // 坐标轴
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(startX, startY, startX, startY - chartHeight);
        g2d.drawLine(startX, startY, startX + chartWidth, startY);

        // Y轴刻度
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        int ticks = 5;
        for (int i = 0; i <= ticks; i++) {
            double val = maxValue / ticks * i;
            int y = startY - (int) (val / maxValue * chartHeight);
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.drawLine(startX, y, startX + chartWidth, y);
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawString(String.format("%.0f", val), startX - 50, y + 4);
        }

        // 标题
        g2d.setFont(new Font("微软雅黑", Font.BOLD, 16));
        String title = "各科平均分对比";
        int titleWidth = g2d.getFontMetrics().stringWidth(title);
        g2d.drawString(title, (getWidth() - titleWidth) / 2, 30);

        // 绘制平均分柱
        double[] values = {chineseAvg, mathAvg, englishAvg};
        Color[] colors = {new Color(220, 20, 60), new Color(30, 144, 255), new Color(46, 139, 87)};
        String[] labels = {"语文", "数学", "英语"};

        int x = startX + barGap;
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        for (int i = 0; i < values.length; i++) {
            int barHeight = (int) (values[i] / maxValue * chartHeight);
            g2d.setColor(colors[i]);
            g2d.fillRoundRect(x, startY - barHeight, barWidth, barHeight, 8, 8);
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawRoundRect(x, startY - barHeight, barWidth, barHeight, 8, 8);

            // 数值标签
            String valText = String.format("%.1f", values[i]);
            int textW = g2d.getFontMetrics().stringWidth(valText);
            g2d.drawString(valText, x + (barWidth - textW) / 2, startY - barHeight - 8);

            // X轴标签
            int labelW = g2d.getFontMetrics().stringWidth(labels[i]);
            g2d.drawString(labels[i], x + (barWidth - labelW) / 2, startY + 20);

            x += barWidth + barGap;
        }

        // 整体平均虚线
        int overallY = startY - (int) (overall / maxValue * chartHeight);
        g2d.setColor(new Color(255, 140, 0));
        float[] dash = {6f, 6f};
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, dash, 0f));
        g2d.drawLine(startX, overallY, startX + chartWidth, overallY);
        g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g2d.drawString(String.format("总体均分 %.1f", overall), startX + chartWidth - 110, overallY - 6);

        // 图例
        int legendX = startX + chartWidth - 100;
        int legendY = startY - chartHeight - 10;
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < labels.length; i++) {
            g2d.setColor(colors[i]);
            g2d.fillRect(legendX, legendY + i * 20, 14, 14);
            g2d.setColor(Color.DARK_GRAY);
            g2d.drawRect(legendX, legendY + i * 20, 14, 14);
            g2d.drawString(labels[i], legendX + 20, legendY + 12 + i * 20);
        }
        g2d.setColor(new Color(255, 140, 0));
        g2d.drawLine(legendX, legendY + labels.length * 20 + 4, legendX + 14, legendY + labels.length * 20 + 4);
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawString("总体均分线", legendX + 20, legendY + labels.length * 20 + 8);
    }
    
    /**
     * 获取最大值
     */
    private int getMaxValue(Map<String, Integer>... maps) {
        int max = 0;
        for (Map<String, Integer> map : maps) {
            for (int value : map.values()) {
                if (value > max) {
                    max = value;
                }
            }
        }
        return max;
    }
    
    /**
     * 刷新数据
     */
    public void refreshData() {
        // 创建成绩分析对象
        ScoreAnalysis scoreAnalysis = new ScoreAnalysis(scoreManager.getScores());
        
        // 更新平均分面板
        updateAveragePanel(scoreAnalysis);
        
        // 更新排名表格
        updateRankingTable(scoreAnalysis);
        
        // 更新分布分析面板
        updateDistributionPanel(scoreAnalysis);
        
        // 刷新图表面板
        chartPanel.repaint();
    }
    
    /**
     * 更新平均分面板
     */
    private void updateAveragePanel(ScoreAnalysis scoreAnalysis) {
        // 清空面板
        averagePanel.removeAll();
        
        // 计算平均分
        double chineseAvg = scoreAnalysis.averageChinese();
        double mathAvg = scoreAnalysis.averageMath();
        double englishAvg = scoreAnalysis.averageEnglish();
        double totalAvg = scoreAnalysis.averageTotal();
        double overallAvg = scoreAnalysis.averageOverall();
        int studentCount = studentManager.getStudentMap().size();
        int scoreCount = scoreManager.getScores().size();
        
        // 创建标签
        JLabel titleLabel = new JLabel("班级平均成绩统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel chineseLabel = new JLabel(String.format("语文平均分: %.2f", chineseAvg));
        chineseLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        chineseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel mathLabel = new JLabel(String.format("数学平均分: %.2f", mathAvg));
        mathLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        mathLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel englishLabel = new JLabel(String.format("英语平均分: %.2f", englishAvg));
        englishLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        englishLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel totalLabel = new JLabel(String.format("总分平均分: %.2f", totalAvg));
        totalLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        totalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel overallLabel = new JLabel(String.format("总体平均分: %.2f", overallAvg));
        overallLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        overallLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 获取最高分信息
        Map<String, Double> topScores = scoreAnalysis.getSubjectTopScores();
        JLabel topChineseLabel = new JLabel(String.format("语文最高分: %.2f", topScores.getOrDefault("chinese", 0.0)));
        topChineseLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        topChineseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel topMathLabel = new JLabel(String.format("数学最高分: %.2f", topScores.getOrDefault("math", 0.0)));
        topMathLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        topMathLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel topEnglishLabel = new JLabel(String.format("英语最高分: %.2f", topScores.getOrDefault("english", 0.0)));
        topEnglishLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        topEnglishLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 添加组件到面板
        JLabel metaLabel = new JLabel(String.format("学生人数: %d    成绩记录: %d", studentCount, scoreCount));
        metaLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        metaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        averagePanel.add(Box.createVerticalGlue());
        averagePanel.add(metaLabel);
        averagePanel.add(titleLabel);
        averagePanel.add(Box.createVerticalStrut(20));
        averagePanel.add(chineseLabel);
        averagePanel.add(Box.createVerticalStrut(10));
        averagePanel.add(mathLabel);
        averagePanel.add(Box.createVerticalStrut(10));
        averagePanel.add(englishLabel);
        averagePanel.add(Box.createVerticalStrut(10));
        averagePanel.add(totalLabel);
        averagePanel.add(Box.createVerticalStrut(20));
        averagePanel.add(overallLabel);
        averagePanel.add(Box.createVerticalStrut(20));
        averagePanel.add(topChineseLabel);
        averagePanel.add(Box.createVerticalStrut(5));
        averagePanel.add(topMathLabel);
        averagePanel.add(Box.createVerticalStrut(5));
        averagePanel.add(topEnglishLabel);
        averagePanel.add(Box.createVerticalGlue());
        
        // 刷新面板
        averagePanel.revalidate();
        averagePanel.repaint();
    }
    
    /**
     * 更新排名表格
     */
    private void updateRankingTable(ScoreAnalysis scoreAnalysis) {
        // 清空表格
        rankingTableModel.setRowCount(0);
        
        // 获取成绩和学生信息
        Map<String, Score> scores = scoreManager.getScores();
        Map<String, Student> students = studentManager.getStudentMap();
        
        if (scores.isEmpty()) {
            return;
        }
        
        // 创建成绩列表并排序
        List<Score> scoreList = new ArrayList<>(scores.values());
        scoreList.sort((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore()));
        
        // 添加数据到表格
        int rank = 1;
        for (Score score : scoreList) {
            String studentId = score.getStudentId();
            String studentName = students.containsKey(studentId) ? students.get(studentId).getName() : "未知";
            
            Object[] rowData = {
                    rank++,
                    studentId,
                    studentName,
                    score.getChinese(),
                    score.getMath(),
                    score.getEnglish(),
                    score.getTotalScore()
            };
            rankingTableModel.addRow(rowData);
        }
    }
    
    /**
     * 更新分布分析面板
     */
    private void updateDistributionPanel(ScoreAnalysis scoreAnalysis) {
        // 清空面板
        distributionPanel.removeAll();
        
        // 获取成绩分布
        Map<String, Integer> chineseDistribution = scoreAnalysis.getScoreDistribution("chinese");
        Map<String, Integer> mathDistribution = scoreAnalysis.getScoreDistribution("math");
        Map<String, Integer> englishDistribution = scoreAnalysis.getScoreDistribution("english");
        
        // 创建标签
        JLabel titleLabel = new JLabel("成绩分布统计", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // 创建分布面板
        JPanel chinesePanel = createDistributionSubPanel("语文成绩分布", chineseDistribution);
        JPanel mathPanel = createDistributionSubPanel("数学成绩分布", mathDistribution);
        JPanel englishPanel = createDistributionSubPanel("英语成绩分布", englishDistribution);
        
        // 添加组件到面板
        distributionPanel.add(titleLabel);
        distributionPanel.add(Box.createVerticalStrut(20));
        distributionPanel.add(chinesePanel);
        distributionPanel.add(Box.createVerticalStrut(20));
        distributionPanel.add(mathPanel);
        distributionPanel.add(Box.createVerticalStrut(20));
        distributionPanel.add(englishPanel);
        
        // 刷新面板
        distributionPanel.revalidate();
        distributionPanel.repaint();
    }
    
    /**
     * 创建分布子面板
     */
    private JPanel createDistributionSubPanel(String title, Map<String, Integer> distribution) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        
        // 创建标签
        JLabel excellentLabel = new JLabel(String.format("优秀(90-100分): %d人", distribution.getOrDefault("优秀", 0)));
        JLabel goodLabel = new JLabel(String.format("良好(80-89分): %d人", distribution.getOrDefault("良好", 0)));
        JLabel averageLabel = new JLabel(String.format("中等(70-79分): %d人", distribution.getOrDefault("中等", 0)));
        JLabel passLabel = new JLabel(String.format("及格(60-69分): %d人", distribution.getOrDefault("及格", 0)));
        JLabel failLabel = new JLabel(String.format("不及格(0-59分): %d人", distribution.getOrDefault("不及格", 0)));
        
        // 添加组件到面板
        panel.add(excellentLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(goodLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(averageLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(passLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(failLabel);
        
        return panel;
    }
    

}