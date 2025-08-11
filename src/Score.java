//成绩类
public class Score {
    private String studentId;
    private double chinese;
    private double math;
    private double english;
    private final double totalScore;
    public Score(String studentId, double chinese, double math, double english) {
        this.studentId = studentId;
        this.chinese = chinese;
        this.math = math;
        this.english = english;
        this.totalScore =chinese+math+english;
    }

    public String getStudentId() {
        return studentId;
    }

    public double getChinese() {
        return chinese;
    }

    public double getMath() {
        return math;
    }

    public double getEnglish() {
        return english;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setChinese(double chinese) {
        this.chinese = chinese;
    }

    public void setMath(double math) {
        this.math = math;
    }

    public void setEnglish(double english) {
        this.english = english;
    }


    @Override
    public String toString() {
        return "{" +
                "studentId='" + studentId + '\'' +
                ", chinese=" + chinese +
                ", math=" + math +
                ", english=" + english +
                ", totlesocre=" + totalScore +
                '}';
    }
}
