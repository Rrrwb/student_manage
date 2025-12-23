package dao.impl;

import dao.ScoreDao;
import entity.Score;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;
import utils.DbUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScoreDaoImpl implements ScoreDao {
    private final QueryRunner runner = new QueryRunner();

    /**
     * 查询所有成绩
     * @return 所有成绩列表
     */
    @Override
    public List<Score> findAll() {
        String sql = "SELECT student_id as studentId, chinese, math, english FROM scores";
        try (Connection conn = DbUtil.getConnection()) {
            return runner.query(conn, sql, new BeanListHandler<>(Score.class));
        } catch (SQLException e) {
            throw new RuntimeException("查询成绩失败", e);
        }
    }

    /**
     * 根据学号查询成绩
     * @param studentId 学号
     * @return 成绩对象
     */
    @Override
    public Score findById(String studentId) {
        String sql = "SELECT student_id as studentId, chinese, math, english FROM scores WHERE student_id = ?";
        try (Connection conn = DbUtil.getConnection()) {
            List<Score> scores = runner.query(conn, sql, new BeanListHandler<>(Score.class), studentId);
            return scores.isEmpty() ? null : scores.get(0);
        } catch (SQLException e) {
            throw new RuntimeException("查询成绩失败", e);
        }
    }

    /**
     * 新增成绩
     * @param score 成绩对象
     */
    @Override
    public void insert(Score score) {
        String sql = "INSERT INTO scores (student_id, chinese, math, english) VALUES (?,?,?,?)";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql,
                    score.getStudentId(),
                    score.getChinese(),
                    score.getMath(),
                    score.getEnglish());
        } catch (SQLException e) {
            throw new RuntimeException("新增成绩失败", e);
        }
    }

    /**
     * 更新成绩
     * @param score 成绩对象
     */
    @Override
    public void update(Score score) {
        String sql = "UPDATE scores SET chinese=?, math=?, english=? WHERE student_id=?";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql,
                    score.getChinese(),
                    score.getMath(),
                    score.getEnglish(),
                    score.getStudentId());
        } catch (SQLException e) {
            throw new RuntimeException("更新成绩失败", e);
        }
    }
    /**
     * 删除成绩
     * @param studentId 学号
     */
    @Override
    public void delete(String studentId) {
        String sql = "DELETE FROM scores WHERE student_id=?";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql, studentId);
        } catch (SQLException e) {
            throw new RuntimeException("删除成绩失败", e);
        }
    }

}