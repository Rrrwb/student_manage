import java.time.LocalDate;

//学生类
public class Student {
    //学号,姓名,年龄,专业,入学日期
    private String studentID;
    private String name;
    private int age;
    private String major;
    private LocalDate enrollDate;

    //构造函数
    public Student(String studentID, String name, int age, String major, LocalDate enrollDate) {
        this.studentID = studentID;
        this.name = name;
        this.age = age;
        this.major = major;
        this.enrollDate = enrollDate;
    }

    //get和set方法
    public String getStudentID() {
        return studentID;
    }
    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
    }
    public String getMajor() {
        return major;
    }
    public void setMajor(String major) {
        this.major = major;
    }

    public LocalDate getEnrollDate() {
        return enrollDate;
    }

    public void setEnrollDate(LocalDate enrollDate) {
        this.enrollDate = enrollDate;
    }

    //重写tostring方法输出
    @Override
    public String toString() {
        return "{" +
                "学号='" + studentID + '\'' +
                ", 姓名='" + name + '\'' +
                ", 年龄=" + age +
                ", 专业='" + major + '\'' +
                ", 入学日期=" + enrollDate +
                '}';
    }
}
