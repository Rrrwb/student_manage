package service;

import dao.ScoreDao;
import dao.impl.ScoreDaoImpl;
import entity.Score;

import java.util.LinkedHashMap;
import java.util.Map;

//成绩管理类
public class ScoreManager {
    private final ScoreDao scoreDao = new ScoreDaoImpl();

    public Map<String, Score> getScores() {
        Map<String, Score> map = new LinkedHashMap<>();
        for (Score s : scoreDao.findAll()) {
            map.put(s.getStudentId(), s);
        }
        return map;
    }

    @Override
    public String toString() {
        return "service.ScoreManager{" +
                "scores=" + getScores() +
                '}';
    }

    //添加成绩
    public boolean addScore(Score score){
        if(scoreDao.findById(score.getStudentId()) != null){
            System.out.println("成绩已经存在，添加失败");
            return false;
        }
        scoreDao.insert(score);
        System.out.println("成绩添加成功");
        return true;
    }
    //删除成绩
    public boolean deleteScore(String studentId){
        if(scoreDao.findById(studentId)==null){
            System.out.println("学号不存在，成绩删除失败");
            return false;
        }
        scoreDao.delete(studentId);
        System.out.println("成绩删除成功");
        return true;
    }

    //更新成绩
    public boolean updateScore(Score updatescore){
        if(scoreDao.findById(updatescore.getStudentId())==null){
            System.out.println("无此学号，成绩更新失败");
            return false;
        }
        scoreDao.update(updatescore);
        System.out.println("成绩更新成功");
        return true;
    }

    //查询成绩
    public Score getScoreById(String studentId){
        return scoreDao.findById(studentId);
    }

}