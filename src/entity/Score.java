package entity;

import lombok.Data;
import lombok.NoArgsConstructor;

//成绩类
@Data
@NoArgsConstructor
public class Score {
    private String studentId;
    private double chinese;
    private double math;
    private double english;
    private double totalScore;


    public Score(String studentId, double chinese, double math, double english) {
        this.studentId = studentId;
        this.chinese = chinese;
        this.math = math;
        this.english = english;
        this.totalScore = chinese + math + english;
    }


    /**
     * 获取平均分
     */
    public double getAverageScore() {
        return totalScore / 3.0;
    }

    /**
     * 获取等级评定
     */
    public String getGradeLevel() {
        double average = getAverageScore();
        if (average >= 90) return "优秀";
        if (average >= 80) return "良好";
        if (average >= 70) return "中等";
        if (average >= 60) return "及格";
        return "不及格";
    }

}