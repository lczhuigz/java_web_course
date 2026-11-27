package cn.lczhuigz.lab06.entity;


public class Student {
    private Integer id;
    private String  sno;
    private String  name;
    private String  gender;
    private Integer age;
    private String  major;

    public Student() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getSno() { return sno; }
    public void setSno(String sno) { this.sno = sno; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", sno='" + sno + "', name='" + name +
                "', gender='" + gender + "', age=" + age + ", major='" + major + "'}";
    }
}