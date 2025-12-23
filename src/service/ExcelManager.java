package service;

import entity.Score;
import entity.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Excel 导入管理类
 */
public class ExcelManager {
    private final StudentManager studentManager;
    private final ScoreManager scoreManager;

    public ExcelManager(StudentManager studentManager, ScoreManager scoreManager) {
        this.studentManager = studentManager;
        this.scoreManager = scoreManager;
    }

    /**
     * 从 Excel 文件导入学生数据
     * @param filePath Excel 文件路径
     * @return 导入成功的学生数量
     */
    public int importStudentsFromExcel(String filePath) {
        int importedCount = 0;
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // 假设第一个工作表包含学生数据
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                System.out.println("Excel 文件为空或格式不正确");
                return 0;
            }

            // 验证表头
            if (!isValidStudentHeader(headerRow)) {
                System.out.println("Excel 表头格式不正确，应为：学号,姓名,年龄,专业,入学日期");
                return 0;
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String studentId = getCellValueAsString(row.getCell(0));
                    String name = getCellValueAsString(row.getCell(1));
                    int age = (int) row.getCell(2).getNumericCellValue();
                    String major = getCellValueAsString(row.getCell(3));
                    String enrollDateStr = getCellValueAsString(row.getCell(4));
                    
                    // 尝试解析多种日期格式
                    LocalDate enrollDate = parseDate(enrollDateStr);

                    // 创建学生对象并添加
                    Student student = new Student(studentId, name, age, major, enrollDate);

                    // 检查学号是否已存在
                    if (!studentManager.getStudentMap().containsKey(studentId)) {
                        studentManager.addStudent(student);
                        importedCount++;
                    } else {
                        System.out.println("学号 " + studentId + " 已存在，跳过导入");
                    }
                } catch (Exception e) {
                    System.out.println("导入第 " + (i + 1) + " 行数据失败: " + e.getMessage());
                }
            }

            System.out.println("成功导入 " + importedCount + " 条学生记录");
        } catch (IOException e) {
            System.out.println("读取 Excel 文件失败: " + e.getMessage());
        }

        return importedCount;
    }

    /**
     * 将学生信息导出到 Excel
     * @param filePath 目标 Excel 路径
     */
    public void exportStudentsToExcel(String filePath) {
        Map<String, Student> students = studentManager.getStudentMap();
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("学生信息");

            // 表头
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("学号");
            header.createCell(1).setCellValue("姓名");
            header.createCell(2).setCellValue("年龄");
            header.createCell(3).setCellValue("专业");
            header.createCell(4).setCellValue("入学日期");

            int rowIndex = 1;
            for (Student student : students.values()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(student.getStudentID());
                row.createCell(1).setCellValue(student.getName());
                row.createCell(2).setCellValue(student.getAge());
                row.createCell(3).setCellValue(student.getMajor());
                row.createCell(4).setCellValue(student.getEnrollDate().toString());
            }

            autosizeColumns(sheet, 5);
            workbook.write(fos);
            System.out.println("学生数据已导出到 Excel");
        } catch (IOException e) {
            throw new RuntimeException("导出学生数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从 Excel 文件导入成绩数据
     * @param filePath Excel 文件路径
     * @return 导入成功的成绩数量
     */
    public int importScoresFromExcel(String filePath) {
        int importedCount = 0;
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // 假设第一个工作表包含成绩数据
            Row headerRow = sheet.getRow(0);

            if (headerRow == null) {
                System.out.println("Excel 文件为空或格式不正确");
                return 0;
            }

            // 验证表头
            if (!isValidScoreHeader(headerRow)) {
                System.out.println("Excel 表头格式不正确，应为：学号,语文,数学,英语");
                return 0;
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                try {
                    String studentId = getCellValueAsString(row.getCell(0));
                    double chinese = row.getCell(1).getNumericCellValue();
                    double math = row.getCell(2).getNumericCellValue();
                    double english = row.getCell(3).getNumericCellValue();

                    // 创建成绩对象并添加
                    Score score = new Score(studentId, chinese, math, english);

                    // 检查学号是否已存在
                    if (studentManager.getStudentMap().containsKey(studentId)) {
                        // 如果成绩已存在则更新，否则添加
                        if (scoreManager.getScoreById(studentId) != null) {
                            scoreManager.updateScore(score);
                        } else {
                            scoreManager.addScore(score);
                        }
                        importedCount++;
                    } else {
                        System.out.println("学号 " + studentId + " 不存在于学生表中，跳过导入");
                    }
                } catch (Exception e) {
                    System.out.println("导入第 " + (i + 1) + " 行成绩数据失败: " + e.getMessage());
                }
            }

            System.out.println("成功导入 " + importedCount + " 条成绩记录");
        } catch (IOException e) {
            System.out.println("读取 Excel 文件失败: " + e.getMessage());
        }

        return importedCount;
    }

    /**
     * 将成绩信息导出到 Excel
     * @param filePath 目标 Excel 路径
     */
    public void exportScoresToExcel(String filePath) {
        Map<String, Score> scores = scoreManager.getScores();
        Map<String, Student> students = studentManager.getStudentMap();

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath)) {

            Sheet sheet = workbook.createSheet("成绩信息");

            // 表头
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("学号");
            header.createCell(1).setCellValue("姓名");
            header.createCell(2).setCellValue("语文");
            header.createCell(3).setCellValue("数学");
            header.createCell(4).setCellValue("英语");
            header.createCell(5).setCellValue("总分");

            int rowIndex = 1;
            for (Score score : scores.values()) {
                Row row = sheet.createRow(rowIndex++);
                String studentId = score.getStudentId();
                String studentName = students.containsKey(studentId) ? students.get(studentId).getName() : "未知";

                row.createCell(0).setCellValue(studentId);
                row.createCell(1).setCellValue(studentName);
                row.createCell(2).setCellValue(score.getChinese());
                row.createCell(3).setCellValue(score.getMath());
                row.createCell(4).setCellValue(score.getEnglish());
                row.createCell(5).setCellValue(score.getTotalScore());
            }

            autosizeColumns(sheet, 6);
            workbook.write(fos);
            System.out.println("成绩数据已导出到 Excel");
        } catch (IOException e) {
            throw new RuntimeException("导出成绩数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证学生数据表头
     */
    private boolean isValidStudentHeader(Row headerRow) {
        String col0 = getCellValueAsString(headerRow.getCell(0));
        String col1 = getCellValueAsString(headerRow.getCell(1));
        String col2 = getCellValueAsString(headerRow.getCell(2));
        String col3 = getCellValueAsString(headerRow.getCell(3));
        String col4 = getCellValueAsString(headerRow.getCell(4));

        return "学号".equals(col0) && "姓名".equals(col1) && "年龄".equals(col2) &&
               "专业".equals(col3) && "入学日期".equals(col4);
    }

    /**
     * 验证成绩数据表头
     */
    private boolean isValidScoreHeader(Row headerRow) {
        String col0 = getCellValueAsString(headerRow.getCell(0));
        String col1 = getCellValueAsString(headerRow.getCell(1));
        String col2 = getCellValueAsString(headerRow.getCell(2));
        String col3 = getCellValueAsString(headerRow.getCell(3));

        return "学号".equals(col0) && "语文".equals(col1) && "数学".equals(col2) && "英语".equals(col3);
    }

    /**
     * 获取单元格值为字符串
     */
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    // 如果是日期格式，将其转换为LocalDate
                    return cell.getDateCellValue().toString();
                } else {
                    // 检查是否为整数
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * 解析日期字符串，支持多种格式
     */
    private LocalDate parseDate(String dateStr) {
        // 常见的日期格式
        String[] patterns = {
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "dd-MM-yyyy",
            "dd/MM/yyyy",
            "MM-dd-yyyy",
            "MM/dd/yyyy"
        };

        for (String pattern : patterns) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                return LocalDate.parse(dateStr.trim(), formatter);
            } catch (Exception e) {
                // 尝试下一个格式
            }
        }

        // 如果所有格式都失败，抛出异常
        throw new IllegalArgumentException("无法解析日期: " + dateStr + "，支持的格式包括：yyyy-MM-dd, yyyy/MM/dd 等");
    }

    /**
     * 自动调整列宽
     */
    private void autosizeColumns(Sheet sheet, int columnCount) {
        for (int i = 0; i < columnCount; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}