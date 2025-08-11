import java.util.HashMap;
import java.util.Map;

//学生管理类
public class StudentManager {
    //用Map存储学生对象
    private final Map<String,Student> studentMap=new HashMap<>();

    public Map<String, Student> getStudentMap() {
        return studentMap;
    }

    @Override
    public String toString() {
        return "StudentManager{" +
                "studentMap=" + studentMap +
                '}';
    }

    //显示全部学生
    public void showStudents(){
        if(studentMap.isEmpty()){
            System.out.println("暂无学生");
            return;
        }
        for(Student student:studentMap.values()){
            System.out.println(student);
        }
    }





    //根据学号添加学生
    public void addStudent(Student student) {
        if (studentMap.containsKey(student.getStudentID())) {
            System.out.println("学号已经存在，添加失败");
            return;
        }
        studentMap.put(student.getStudentID(), student);
        System.out.println("添加成功");
    }

    //根据学号删除学生
    public void deletStudent(String studentID) {
        if (studentMap.containsKey(studentID)){
            studentMap.remove(studentID);
            System.out.println("删除成功");
        } else {
            System.out.println("学号不存在，删除失败");
        }
    }

    //修改信息
    public void updateStudent(Student updateStudent) {
        if (studentMap.containsKey(updateStudent.getStudentID())) {
            studentMap.put(updateStudent.getStudentID(), updateStudent);
            System.out.println("更新成功");
        } else {
            System.out.println("学号不存在，更新失败");
        }
    }

    //查询信息
    public Student getStudentById(String studentID) {
        if (studentMap.containsKey(studentID)) {
            return studentMap.get(studentID);
        } else {
            System.out.println("未找到该学号的学生");
            return null;
        }
    }











}
