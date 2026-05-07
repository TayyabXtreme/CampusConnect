package model;

import java.io.Serializable;
import java.util.Date;

public class Attendance implements Serializable {
    private static final long serialVersionUID = 2L;

    private int id;
    private String studentId;
    private String courseName;
    private Date date;
    private String status; // PRESENT, ABSENT, LATE

    public Attendance() {}

    public Attendance(String studentId, String courseName, Date date, String status) {
        this.studentId = studentId;
        this.courseName = courseName;
        this.date = date;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Attendance{" + studentId + ", " + courseName + ", " + status + "}";
    }
}
