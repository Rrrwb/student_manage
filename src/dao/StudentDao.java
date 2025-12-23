package dao;

import entity.Student;

import java.util.List;

public interface StudentDao {
    /**
     * 查询所有学生
     * @return 所有学生列表
     */
    List<Student> findAll();
    /**
     * 根据学号查询学生
     * @param studentId 学号
     * @return 学生信息
     */
    Student findById(String studentId);
    /**
     * 新增学生
     * @param student 新增的学生信息
     */
    void insert(Student student);

    /**
     * 更新 学生
     * @param student
     */
    void update(Student student);
    /**
     * 删除学生
     * @param studentId 学号
     */
    void delete(String studentId);
    /**
     * 删除所有学生
     */
    void deleteAll();
}

