package dao;

import entity.Score;
import java.util.List;

public interface ScoreDao {
    /**
     * 查询所有成绩
     * @return 所有成绩列表
     */
    List<Score> findAll();
    /**
     * 根据学号查询成绩
     * @param studentId 学号
     * @return 成绩对象
     */
    Score findById(String studentId);
    /**
     * 新增成绩
     * @param score 成绩对象
     */
    void insert(Score score);
    /**
     * 更新成绩
     * @param score 成绩对象
     */
    void update(Score score);
    /**
     * 删除成绩
     * @param studentId 学号
     */
    void delete(String studentId);
}

