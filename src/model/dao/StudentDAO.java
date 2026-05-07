package model.dao;

import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private DatabaseConnection dbPool = DatabaseConnection.getInstance();

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students ORDER BY created_at DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return students;
    }

    public Student getStudentById(String studentId) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students WHERE student_id = ?");
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Student s = mapStudent(rs);
                rs.close();
                ps.close();
                return s;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    public boolean addStudent(Student student) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (student_id, first_name, last_name, email, department, semester, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getDepartment());
            ps.setInt(6, student.getSemester());
            ps.setString(7, student.getPhone());
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    public boolean updateStudent(Student student) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE students SET first_name=?, last_name=?, email=?, department=?, semester=?, phone=? "
                + "WHERE student_id=?");
            ps.setString(1, student.getFirstName());
            ps.setString(2, student.getLastName());
            ps.setString(3, student.getEmail());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getSemester());
            ps.setString(6, student.getPhone());
            ps.setString(7, student.getStudentId());
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    public boolean deleteStudent(String studentId) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "DELETE FROM students WHERE student_id = ?");
            ps.setString(1, studentId);
            int rows = ps.executeUpdate();
            ps.close();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    public List<Student> searchStudents(String query) {
        List<Student> students = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM students WHERE "
                + "LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ? "
                + "OR LOWER(student_id) LIKE ? OR LOWER(department) LIKE ? "
                + "ORDER BY created_at DESC");
            String pattern = "%" + query.toLowerCase() + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return students;
    }

    public int getStudentCount() {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM students");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                rs.close();
                ps.close();
                return count;
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return 0;
    }

    public int bulkAddStudents(List<Student> students) {
        Connection conn = null;
        int successCount = 0;
        try {
            conn = dbPool.getConnection();
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO students (student_id, first_name, last_name, email, department, semester, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) ON CONFLICT (student_id) DO NOTHING");
            for (Student student : students) {
                ps.setString(1, student.getStudentId());
                ps.setString(2, student.getFirstName());
                ps.setString(3, student.getLastName());
                ps.setString(4, student.getEmail());
                ps.setString(5, student.getDepartment());
                ps.setInt(6, student.getSemester());
                ps.setString(7, student.getPhone());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            conn.commit();
            ps.close();
            for (int r : results) {
                if (r > 0) successCount++;
            }
        } catch (Exception e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ex) {}
            dbPool.releaseConnection(conn);
        }
        return successCount;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentId(rs.getString("student_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setDepartment(rs.getString("department"));
        s.setSemester(rs.getInt("semester"));
        s.setPhone(rs.getString("phone"));
        s.setEnrolledDate(rs.getDate("enrolled_date"));
        return s;
    }
}
