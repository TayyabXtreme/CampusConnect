package model.dao;

import java.sql.*;

public class AdminDAO {
    private DatabaseConnection dbPool = DatabaseConnection.getInstance();

    public boolean authenticate(String username, String password) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM admins WHERE username = ? AND password = ?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            boolean valid = rs.next();
            rs.close();
            ps.close();
            return valid;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    public String getAdminName(String username) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT full_name FROM admins WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("full_name");
                rs.close();
                ps.close();
                return name;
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
}
