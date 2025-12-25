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

    public double getTotalScore() {
        return chinese+math+english;
    }
}