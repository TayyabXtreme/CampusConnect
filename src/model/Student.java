package model;

import java.io.Serializable;
import java.util.Date;

public class Student implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private int semester;
    private String phone;
    private Date enrolledDate;

    public Student() {}

    public Student(String studentId, String firstName, String lastName, String email,
                   String department, int semester, String phone) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
        this.semester = semester;
        this.phone = phone;
        this.enrolledDate = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Date getEnrolledDate() { return enrolledDate; }
    public void setEnrolledDate(Date enrolledDate) { this.enrolledDate = enrolledDate; }

    @Override
    public String toString() {
        return "Student{" + studentId + ", " + firstName + " " + lastName + ", " + department + "}";
    }
}
