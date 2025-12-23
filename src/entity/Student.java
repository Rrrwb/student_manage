package entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


//学生类
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    //学号,姓名,年龄,专业,入学日期
    private String studentID;
    private String name;
    private int age;
    private String major;
    private LocalDate enrollDate;
    

}