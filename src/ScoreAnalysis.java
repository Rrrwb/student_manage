import java.util.*;

//统计分析类
public class ScoreAnalysis {
    //用Map数据结构存储成绩
    private final Map<String,Score> scoreMap;
    public ScoreAnalysis(Map<String,Score> scores){
        this.scoreMap = scores;
    }
/*
计算各门成绩平均值
 */
    public double averageChinese(){
        if(scoreMap.isEmpty()){
            return 0.0;
        }
        double sum = 0;
        for(Score score : scoreMap.values()){
            sum+= score.getChinese();
        }
        return sum/scoreMap.size();
    }

    public double averageMath(){
        if(scoreMap.isEmpty()){
            return 0.0;
        }
        double sum = 0;
        for(Score score : scoreMap.values()){
            sum+= score.getMath();
        }
        return sum/scoreMap.size();
    }

    public double averageEnglish(){
        if(scoreMap.isEmpty()){
            return 0.0;
        }
        double sum = 0;
        for(Score score : scoreMap.values()){
            sum+= score.getEnglish();
        }
        return sum/scoreMap.size();
    }

    /*
    总分排名
     */
    public void printScoresRanking(StudentManager studentManager) {
        if (scoreMap.isEmpty()) {
            System.out.println("无成绩，无法排名");
            return;
        }
        List<Score> scoreList = new ArrayList<>(scoreMap.values());

        //按总分降序排列  Lambda表达式
        scoreList.sort((s1, s2) -> Double.compare(s2.getTotalScore(), s1.getTotalScore()));

        System.out.println("按总分排名");
        int rank = 1;
        for (Score score : scoreList) {
            Student student = studentManager.getStudentById(score.getStudentId());
            if (student != null) {
                System.out.printf("第%d名:%s,总分:%.2f\n", rank, student.getName(), score.getTotalScore());
                System.out.println("学生信息:" + student);
                System.out.println("成绩详情:" + score);
            } else {
                System.out.printf("第%d名:学号:%s(未找到该学生),总分:%.2f\n", rank,score.getStudentId(), score.getTotalScore());
            }
            System.out.println("------------------------------------------");
            rank++;
        }


    }

    /*
    成绩分布分析
     */
    public void analyzeScoreDistribution() {
        if (scoreMap.isEmpty()) {
            System.out.println("暂无成绩记录");
            return;
        }
        int excellent=0;//240-300
        int pass=0;//180-239
        int fail=0;//0-179

        for (Score score : scoreMap.values()) {
            if (score.getTotalScore() >= 240) {
                excellent++;
            }else if (score.getTotalScore() >= 180&&score.getTotalScore()<240) {
                pass++;
            }else if (score.getTotalScore() >= 0&&score.getTotalScore()<180) {
                fail++;
            }
        }
        System.out.println("成绩分布分析");
        System.out.println("优秀(240-300)"+excellent+"人");
        System.out.println("及格(180-240)"+pass+"人");
        System.out.println("不及格(0-180)"+fail+"人");
    }
}
