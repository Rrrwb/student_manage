package dao.impl;

import dao.StudentDao;
import entity.Student;
import org.apache.commons.dbutils.QueryRunner;
import utils.DbUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问对象实现类
 * 提供对学生表的增删改查操作
 */
public class StudentDaoImpl implements StudentDao {
    // 使用DbUtils的QueryRunner进行数据库操作
    private final QueryRunner runner = new QueryRunner();

    /**
     * 查询所有学生信息
     * @return 学生信息列表
     */
    @Override
    public List<Student> findAll() {
        String sql = "SELECT student_id AS studentID, name, age, major, enroll_date AS enrollDate FROM students";
        try (Connection conn = DbUtil.getConnection()) {
            return runner.query(conn, sql, rs -> {
                List<Student> students = new ArrayList<>();
                while (rs.next()) {
                    Student student = new Student();
                    // 设置学生基本信息
                    student.setStudentID(rs.getString("studentID"));
                    student.setName(rs.getString("name"));
                    student.setAge(rs.getInt("age"));
                    student.setMajor(rs.getString("major"));
                    // 处理入学日期转换（从java.sql.Date转换为java.time.LocalDate）
                    Date enrollDate = rs.getDate("enrollDate");
                    if (enrollDate != null) {
                        student.setEnrollDate(enrollDate.toLocalDate());
                    }
                    students.add(student);
                }
                return students;
            });
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败", e);
        }
    }

    /**
     * 根据学号查询学生信息
     * @param studentId 学生学号
     * @return 学生信息，如果不存在则返回null
     */
    @Override
    public Student findById(String studentId) {
        String sql = "SELECT student_id AS studentID, name, age, major, enroll_date AS enrollDate FROM students WHERE student_id = ?";
        try (Connection conn = DbUtil.getConnection()) {
            return runner.query(conn, sql, rs -> {
                if (rs.next()) {
                    Student student = new Student();
                    // 设置学生基本信息
                    student.setStudentID(rs.getString("studentID"));
                    student.setName(rs.getString("name"));
                    student.setAge(rs.getInt("age"));
                    student.setMajor(rs.getString("major"));
                    // 处理入学日期转换（从java.sql.Date转换为java.time.LocalDate）
                    Date enrollDate = rs.getDate("enrollDate");
                    if (enrollDate != null) {
                        student.setEnrollDate(enrollDate.toLocalDate());
                    }
                    return student;
                }
                return null;
            }, studentId);
        } catch (SQLException e) {
            throw new RuntimeException("查询学生失败", e);
        }
    }

    /**
     * 插入新的学生信息
     * @param student 学生信息对象
     */
    @Override
    public void insert(Student student) {
        String sql = "INSERT INTO students (student_id, name, age, major, enroll_date) VALUES (?,?,?,?,?)";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql,
                    student.getStudentID(),
                    student.getName(),
                    student.getAge(),
                    student.getMajor(),
                    Date.valueOf(student.getEnrollDate())); // 将LocalDate转换为Date进行存储
        } catch (SQLException e) {
            throw new RuntimeException("新增学生失败", e);
        }
    }

    /**
     * 更新学生信息
     * @param student 学生信息对象
     */
    @Override
    public void update(Student student) {
        String sql = "UPDATE students SET name=?, age=?, major=?, enroll_date=? WHERE student_id=?";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql,
                    student.getName(),
                    student.getAge(),
                    student.getMajor(),
                    Date.valueOf(student.getEnrollDate()), // 将LocalDate转换为Date进行存储
                    student.getStudentID());
        } catch (SQLException e) {
            throw new RuntimeException("更新学生失败", e);
        }
    }

    /**
     * 根据学号删除学生信息
     * @param studentId 学生学号
     */
    @Override
    public void delete(String studentId) {
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql, studentId);
        } catch (SQLException e) {
            throw new RuntimeException("删除学生失败", e);
        }
    }

    /**
     * 删除所有学生信息
     */
    @Override
    public void deleteAll() {
        String sql = "DELETE FROM students";
        try (Connection conn = DbUtil.getConnection()) {
            runner.update(conn, sql);
        } catch (SQLException e) {
            throw new RuntimeException("清空学生表失败", e);
        }
    }
}