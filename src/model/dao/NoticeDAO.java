package model.dao;

import model.Notice;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoticeDAO {
    private DatabaseConnection dbPool = DatabaseConnection.getInstance();

    public List<Notice> getAllNotices() {
        List<Notice> notices = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM notices WHERE is_active = true ORDER BY posted_at DESC");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                notices.add(mapNotice(rs));
            }
            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            dbPool.releaseConnection(conn);
        }
        return notices;
    }

    public Notice getNoticeById(int id) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM notices WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Notice n = mapNotice(rs);
                rs.close();
                ps.close();
                return n;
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

    public boolean addNotice(Notice notice) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO notices (title, content, category, posted_by) VALUES (?, ?, ?, ?)");
            ps.setString(1, notice.getTitle());
            ps.setString(2, notice.getContent());
            ps.setString(3, notice.getCategory());
            ps.setString(4, notice.getPostedBy());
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

    public boolean updateNotice(Notice notice) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE notices SET title=?, content=?, category=? WHERE id=?");
            ps.setString(1, notice.getTitle());
            ps.setString(2, notice.getContent());
            ps.setString(3, notice.getCategory());
            ps.setInt(4, notice.getId());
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

    public boolean deleteNotice(int id) {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE notices SET is_active = false WHERE id = ?");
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

    public int getActiveNoticeCount() {
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM notices WHERE is_active = true");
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

    private Notice mapNotice(ResultSet rs) throws SQLException {
        Notice n = new Notice();
        n.setId(rs.getInt("id"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setCategory(rs.getString("category"));
        n.setPostedBy(rs.getString("posted_by"));
        n.setPostedAt(rs.getTimestamp("posted_at"));
        n.setActive(rs.getBoolean("is_active"));
        return n;
    }
}
