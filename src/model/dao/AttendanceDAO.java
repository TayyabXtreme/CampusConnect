package model.dao;

import model.Attendance;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    private DatabaseConnection dbPool = DatabaseConnection.getInstance();

    public List<Attendance> getAllAttendance() {
        List<Attendance> records = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM attendance ORDER BY date DESC, created_at DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(mapAttendance(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return records;
    }

    public List<Attendance> getAttendanceByStudent(String studentId) {
        List<Attendance> records = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM attendance WHERE student_id = ? ORDER BY date DESC");
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(mapAttendance(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return records;
    }

    public List<Attendance> getAttendanceByCourse(String courseName) {
        List<Attendance> records = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM attendance WHERE course_name = ? ORDER BY date DESC");
            ps.setString(1, courseName);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                records.add(mapAttendance(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return records;
    }

    public boolean markAttendance(Attendance attendance) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO attendance (student_id, course_name, date, status) VALUES (?, ?, ?, ?)");
            ps.setString(1, attendance.getStudentId());
            ps.setString(2, attendance.getCourseName());
            ps.setDate(3, new java.sql.Date(attendance.getDate().getTime()));
            ps.setString(4, attendance.getStatus());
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

    public boolean deleteAttendance(int id) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement("DELETE FROM attendance WHERE id = ?");
            ps.setInt(1, id);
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

    public int getTodayPresentCount() {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM attendance WHERE date = CURRENT_DATE AND status = 'PRESENT'");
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

    public int bulkMarkAttendance(List<Attendance> records) {
        Connection conn = null;
        int successCount = 0;
        try {
            conn = dbPool.getConnection();
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO attendance (student_id, course_name, date, status) VALUES (?, ?, ?, ?)");
            for (Attendance a : records) {
                ps.setString(1, a.getStudentId());
                ps.setString(2, a.getCourseName());
                ps.setDate(3, new java.sql.Date(a.getDate().getTime()));
                ps.setString(4, a.getStatus());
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

    private Attendance mapAttendance(ResultSet rs) throws SQLException {
        Attendance a = new Attendance();
        a.setId(rs.getInt("id"));
        a.setStudentId(rs.getString("student_id"));
        a.setCourseName(rs.getString("course_name"));
        a.setDate(rs.getDate("date"));
        a.setStatus(rs.getString("status"));
        return a;
    }
}
