package service;

import dao.StudentDao;
import dao.impl.StudentDaoImpl;
import entity.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//学生管理类
public class StudentManager {
    private final StudentDao studentDao = new StudentDaoImpl();

    public Map<String, Student> getStudentMap() {
        // 按查询结果构建最新数据的有序 Map，兼容原调用方
        Map<String, Student> map = new LinkedHashMap<>();
        for (Student s : studentDao.findAll()) {
            map.put(s.getStudentID(), s);
        }
        return map;
    }

    @Override
    public String toString() {
        return "StudentManager{" +
                "studentMap=" + getStudentMap() +
                '}';
    }

    //根据学号添加学生
    public void addStudent(Student student) {
        if (studentDao.findById(student.getStudentID()) != null) {
            throw new IllegalStateException("学号已经存在，添加失败");
        }
        studentDao.insert(student);
        System.out.println("添加成功");
    }

    //根据学号删除学生
    public void deleteStudent(String studentID) {
        if (studentDao.findById(studentID) == null){
            throw new IllegalStateException("学号不存在，删除失败");
        }
        studentDao.delete(studentID);
        System.out.println("删除成功");
    }

    //修改信息
    public void updateStudent(Student updateStudent) {
        if (studentDao.findById(updateStudent.getStudentID()) == null) {
            throw new IllegalStateException("学号不存在，更新失败");
        }
        studentDao.update(updateStudent);
        System.out.println("更新成功");
    }

    //查询信息
    public Student getStudentById(String studentID) {
        return studentDao.findById(studentID);
    }
    
    /**
     * 根据姓名搜索学生
     */
    public List<Student> searchStudentsByName(String name) {
        List<Student> result = new ArrayList<>();
        for (Student student : studentDao.findAll()) {
            if (student.getName().contains(name)) {
                result.add(student);
            }
        }
        return result;
    }
    
    /**
     * 根据专业搜索学生
     */
    public List<Student> searchStudentsByMajor(String major) {
        List<Student> result = new ArrayList<>();
        for (Student student : studentDao.findAll()) {
            if (student.getMajor().contains(major)) {
                result.add(student);
            }
        }
        return result;
    }
    
    /**
     * 根据入学年份搜索学生
     */
    public List<Student> searchStudentsByEnrollYear(int year) {
        List<Student> result = new ArrayList<>();
        for (Student student : studentDao.findAll()) {
            if (student.getEnrollDate().getYear() == year) {
                result.add(student);
            }
        }
        return result;
    }
    
    /**
     * 获取学生总数
     */
    public int getTotalStudents() {
        return studentDao.findAll().size();
    }
    
    /**
     * 获取各专业学生分布
     */
    public Map<String, Integer> getMajorDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        Map<String, Student> studentMap = getStudentMap();
        for (Student student : studentMap.values()) {
            String major = student.getMajor();
            distribution.put(major, distribution.getOrDefault(major, 0) + 1);
        }
        return distribution;
    }
}