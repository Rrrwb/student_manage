import java.util.Scanner;
import java.util.Map;
import java.time.LocalDate;

public class MainSystem {
    private static final ScoreManager scoreManager = new ScoreManager();
    private static final StudentManager studentManager = new StudentManager();
    private static final FileManager fileManager = new FileManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            showMainMenu();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    studentInfoMenu();
                    break;
                case "2":
                    scoreMenu();
                    break;
                case "3":
                    statisticsMenu();
                    break;
                case "4":
                    dataMenu();
                    break;
                case "5":
                    System.out.println("系统已退出，再见！");
                    return;
                default:
                    System.out.println("无效选项，请重新输入。");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n=== 学生管理系统 ===");
        System.out.println("1. 学生信息管理");
        System.out.println("2. 成绩管理");
        System.out.println("3. 统计分析");
        System.out.println("4. 数据管理");
        System.out.println("5. 退出系统");
        System.out.print("请选择功能编号：");
    }

    private static void studentInfoMenu() {
        System.out.println("\n-- 学生信息管理 --");
        System.out.println("1. 添加学生");
        System.out.println("2. 删除学生");
        System.out.println("3. 修改学生信息");
        System.out.println("4. 查询学生信息");
        System.out.println("5. 显示全部学生信息");
        System.out.print("请选择操作编号：");
        String input = scanner.nextLine();
        switch (input) {
            case "1":
                addStudentWithValidation();
                break;
            case "2":
                System.out.print("请输入要删除的学号：");
                String delId = scanner.nextLine();
                studentManager.deletStudent(delId);
                break;
            case "3":
                updateStudentWithValidation();
                break;
            case "4":
                System.out.print("请输入要查询的学号：");
                String queryId = scanner.nextLine();
                Student stu = studentManager.getStudentById(queryId);
                if (stu != null) {
                    System.out.println(stu);
                }
                break;
            case "5":
                studentManager.showStudents();
                break;
            default:
                System.out.println("无效选项！");
        }
    }

    private static void scoreMenu() {
        System.out.println("\n-- 成绩管理 --");
        System.out.println("1. 录入成绩");
        System.out.println("2. 修改成绩");
        System.out.println("3. 删除成绩记录");
        System.out.println("4. 查询学生成绩");
        System.out.println("5. 显示所有成绩");
        System.out.print("请选择操作编号：");
        String input = scanner.nextLine();
        switch (input) {
            case "1":
                addScoreWithValidation();
                break;
            case "2":
                updateScoreWithValidation();
                break;
            case "3":
                System.out.print("请输入要删除成绩的学号：");
                String delScoreId = scanner.nextLine();
                scoreManager.deleteScore(delScoreId);
                break;
            case "4":
                System.out.print("请输入要查询成绩的学号：");
                String queryScoreId = scanner.nextLine();
                Score score = scoreManager.getScoreById(queryScoreId);
                if (score != null) {
                    System.out.println(score);
                }
                break;
            case "5":
                scoreManager.showScores();
                break;
            default:
                System.out.println("无效选项！");
        }
    }

    private static void statisticsMenu() {
        // 每次进入都重新分析，保证数据实时
        ScoreAnalysis scoreAnalysis = new ScoreAnalysis(scoreManager.getScores());
        System.out.println("\n-- 统计分析 --");
        System.out.println("1. 班级成绩平均分");
        System.out.println("2. 学生成绩排名");
        System.out.println("3. 成绩分布分析");
        System.out.print("请选择操作编号：");
        String input = scanner.nextLine();
        switch (input) {
            case "1":
                System.out.printf("语文平均分：%.2f\n", scoreAnalysis.averageChinese());
                System.out.printf("数学平均分：%.2f\n", scoreAnalysis.averageMath());
                System.out.printf("英语平均分：%.2f\n", scoreAnalysis.averageEnglish());
                break;
            case "2":
                scoreAnalysis.printScoresRanking(studentManager);
                break;
            case "3":
                scoreAnalysis.analyzeScoreDistribution();
                break;
            default:
                System.out.println("无效选项！");
        }
    }

    private static void dataMenu() {
        System.out.println("\n-- 数据管理 --");
        System.out.println("1. 保存学生数据到文件");
        System.out.println("2. 保存成绩数据到文件");
        System.out.println("3. 从文件加载学生数据");
        System.out.println("4. 从文件加载成绩数据");
        System.out.println("5. 备份数据");
        System.out.print("请选择操作编号：");
        String input = scanner.nextLine();
        switch (input) {
            case "1":
                fileManager.saveStudent(studentManager.getStudentMap());
                break;
            case "2":
                fileManager.saveScore(scoreManager.getScores());
                break;
            case "3":
                Map<String, Student> loadedStudents = fileManager.loadStudents();
                // 将加载的数据赋值给studentManager
                studentManager.getStudentMap().clear(); // 清空现有数据
                studentManager.getStudentMap().putAll(loadedStudents); // 添加加载的数据
                break;
            case "4":
                Map<String, Score> loadedScores = fileManager.loadScores();
                // 将加载的数据赋值给studentManager
                scoreManager.getScores().clear(); // 清空现有数据
                scoreManager.getScores().putAll(loadedScores); // 添加加载的数据
                break;
            case "5":
                fileManager.saveBackup();
                break;
            default:
                System.out.println("无效选项！");
        }
    }

    /**
     * 带验证的添加学生方法
     */
    private static void addStudentWithValidation() {
        String studentId = getValidStudentId(true);
        if (studentId == null) return;

        String name = getValidName();
        if (name == null) return;

        int age = getValidAge();
        if (age == -1) return;

        String major = getValidMajor();
        if (major == null) return;

        LocalDate enrollDate = getValidDate();
        if (enrollDate == null) return;

        Student newStudent = new Student(studentId, name, age, major, enrollDate);
        studentManager.addStudent(newStudent);
    }

    /**
     * 获取有效的学号
     *
     * @param checkDuplicate 是否检查重复
     * @return 有效的学号，如果验证失败返回null
     */
    private static String getValidStudentId(boolean checkDuplicate) {
        while (true) {
            System.out.print("请输入学号：");
            String studentId = scanner.nextLine();

            String errorMsg;
            if (checkDuplicate) {
                errorMsg = ValidationUtil.validateStudentId(studentId, studentManager.getStudentMap());
            } else {
                errorMsg = ValidationUtil.validateStudentIdExists(studentId, studentManager.getStudentMap());
            }

            if (errorMsg == null) {
                return studentId.trim();
            } else {
                System.out.println("错误：" + errorMsg);
                System.out.print("是否重新输入？(y/n)：");
                if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                    return null;
                }
            }
        }
    }

    /**
     * 获取有效的姓名
     *
     * @return 有效的姓名，如果验证失败返回null
     */
    private static String getValidName() {
        while (true) {
            System.out.print("请输入姓名：");
            String name = scanner.nextLine();

            String errorMsg = ValidationUtil.validateName(name);
            if (errorMsg == null) {
                return name.trim();
            } else {
                System.out.println("错误：" + errorMsg);
                System.out.print("是否重新输入？(y/n)：");
                if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                    return null;
                }
            }
        }
    }

    /**
     * 获取有效的年龄
     *
     * @return 有效的年龄，如果验证失败返回-1
     */
    private static int getValidAge() {
        while (true) {
            System.out.print("请输入年龄：");
            String ageInput = scanner.nextLine();

            try {
                int age = Integer.parseInt(ageInput);
                String errorMsg = ValidationUtil.validateAge(age);
                if (errorMsg == null) {
                    return age;
                } else {
                    System.out.println("错误：" + errorMsg);
                }
            } catch (NumberFormatException e) {
                System.out.println("错误：年龄必须是整数");
            }

            System.out.print("是否重新输入？(y/n)：");
            if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                return -1;
            }
        }
    }

    /**
     * 获取有效的专业
     *
     * @return 有效的专业，如果验证失败返回null
     */
    private static String getValidMajor() {
        while (true) {
            System.out.print("请输入专业：");
            String major = scanner.nextLine();

            String errorMsg = ValidationUtil.validateMajor(major);
            if (errorMsg == null) {
                return major.trim();
            } else {
                System.out.println("错误：" + errorMsg);
                System.out.print("是否重新输入？(y/n)：");
                if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                    return null;
                }
            }
        }
    }

    /**
     * 获取有效的日期
     *
     * @return 有效的日期，如果验证失败返回null
     */
    private static LocalDate getValidDate() {
        while (true) {
            try {
                System.out.print("请输入入学年份(如2021)：");
                int year = Integer.parseInt(scanner.nextLine());
                System.out.print("请输入入学月份(如9)：");
                int month = Integer.parseInt(scanner.nextLine());
                System.out.print("请输入入学日期(如1)：");
                int day = Integer.parseInt(scanner.nextLine());

                String errorMsg = ValidationUtil.validateDate(year, month, day);
                if (errorMsg == null) {
                    return LocalDate.of(year, month, day);
                } else {
                    System.out.println("错误：" + errorMsg);
                }
            } catch (NumberFormatException e) {
                System.out.println("错误：请输入有效的数字");
            }

            System.out.print("是否重新输入？(y/n)：");
            if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                return null;
            }
        }
    }

    /**
     * 带验证的成绩录入方法
     */
    private static void addScoreWithValidation() {
        String studentId = getValidStudentId(false); // 检查学生是否存在
        if (studentId == null) return;

        // 检查是否已存在成绩
        String duplicateError = ValidationUtil.validateScoreNotExists(studentId, scoreManager.getScores());
        if (duplicateError != null) {
            System.out.println("错误：" + duplicateError);
            return;
        }

        double chinese = getValidScore("语文");
        if (chinese == -1) return;

        double math = getValidScore("数学");
        if (math == -1) return;

        double english = getValidScore("英语");
        if (english == -1) return;

        Score newScore = new Score(studentId, chinese, math, english);
        scoreManager.addScore(newScore);
    }

    /**
     * 获取有效的成绩
     *
     * @param subjectName 科目名称
     * @return 有效的成绩，如果验证失败返回-1
     */
    private static double getValidScore(String subjectName) {
        while (true) {
            System.out.print("请输入" + subjectName + "成绩：");
            String scoreInput = scanner.nextLine();

            try {
                double score = Double.parseDouble(scoreInput);
                String errorMsg = ValidationUtil.validateScore(score, subjectName);
                if (errorMsg == null) {
                    return score;
                } else {
                    System.out.println("错误：" + errorMsg);
                }
            } catch (NumberFormatException e) {
                System.out.println("错误：成绩必须是数字");
            }

            System.out.print("是否重新输入？(y/n)：");
            if (!scanner.nextLine().toLowerCase().startsWith("y")) {
                return -1;
            }
        }
    }

    /**
     * 带验证的修改学生信息方法
     */
    private static void updateStudentWithValidation() {
        System.out.print("请输入要修改的学号：");
        String studentId = scanner.nextLine();

        // 检查学生是否存在
        if (!studentManager.getStudentMap().containsKey(studentId)) {
            System.out.println("错误：学号不存在");
            return;
        }

        String name = getValidName();
        if (name == null) return;

        int age = getValidAge();
        if (age == -1) return;

        String major = getValidMajor();
        if (major == null) return;

        LocalDate enrollDate = getValidDate();
        if (enrollDate == null) return;

        Student updStudent = new Student(studentId, name, age, major, enrollDate);
        studentManager.updateStudent(updStudent);
    }

    /**
     * 带验证的修改成绩方法
     */
    private static void updateScoreWithValidation() {
        System.out.print("请输入要修改成绩的学号：");
        String studentId = scanner.nextLine();

        // 检查学生是否存在
        if (!studentManager.getStudentMap().containsKey(studentId)) {
            System.out.println("错误：学号不存在");
            return;
        }

        // 检查成绩是否存在
        if (!scoreManager.getScores().containsKey(studentId)) {
            System.out.println("错误：该学生没有成绩记录");
            return;
        }

        double chinese = getValidScore("语文");
        if (chinese == -1) return;

        double math = getValidScore("数学");
        if (math == -1) return;

        double english = getValidScore("英语");
        if (english == -1) return;

        Score updScore = new Score(studentId, chinese, math, english);
        scoreManager.updateScore(updScore);
    }
}





/*
StudentManager studentMap = new StudentManager();
Student a = new Student("1", "张三", 20, "软件工程", LocalDate.of(2021, 9,2));
Score a_grade=new Score("1",70,90,100);
        System.out.println(a);
        System.out.println(a_grade);
Student b = new Student("2", "李四", 20, "软件工程", LocalDate.of(2021, 9, 1));
Score b_grade =new Score("2",40,56.6,20.56);
        System.out.println(b);
        System.out.println(b_grade);
Student c=new Student("2","ad",18,"jisuanji",LocalDate.of(2021,9,12));
Score c_grade =new Score("2",50,26.6,32.56);
        studentMap.addStudent(a);
        studentMap.addStudent(b);
        studentMap.updateStudent(c);
        System.out.println(studentMap.getStudentMap().values());
        //studentMap.deletStudent(a.getStudentID());
        System.out.println(studentMap.getStudentMap().values());


//查询学生
Student student =studentMap.getStudentById(c.getStudentID());
        if (student != null) {
        System.out.print("查询结果：");
            System.out.println(student);
        }


//成绩测试

ScoreManager scores=new ScoreManager();
        scores.addScore(b_grade);
        scores.addScore(a_grade);
//scores.deleteScore(b_grade.getStudentId());
        scores.updateScore(c_grade);
        System.out.println(scores.getScores().values());

Score score=scores.getScoreById(a_grade.getStudentId());
        if (score != null) {
        System.out.print("查询结果：");
            System.out.println(score);
        }

ScoreAnalysis scoresAna=new ScoreAnalysis(scores.getScores());
        System.out.println(scoresAna.averageChinese());
        System.out.println(scoresAna.averageMath());
        System.out.println(scoresAna.averageEnglish());

        scoresAna.printScoresRanking(studentMap);
        scoresAna.analyzeScoreDistribution(studentMap);



//


    }*/
