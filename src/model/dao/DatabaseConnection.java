package model.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://ep-cool-boat-a8wqebdf-pooler.eastus2.azure.neon.tech/neondb?sslmode=require";
    private static final String USER = "neondb_owner";
    private static final String PASSWORD = "npg_Y8e2TLPtfiac";
    private static final int POOL_SIZE = 5;

    private static DatabaseConnection instance;
    private BlockingQueue<Connection> connectionPool;

    private DatabaseConnection() {
        connectionPool = new ArrayBlockingQueue<>(POOL_SIZE);
        try {
            Class.forName("org.postgresql.Driver");
            for (int i = 0; i < POOL_SIZE; i++) {
                Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                connectionPool.offer(conn);
            }
            System.out.println("[DB] Connection pool initialized with " + POOL_SIZE + " connections");
        } catch (Exception e) {
            System.err.println("[DB] Failed to initialize connection pool: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() throws InterruptedException, SQLException {
        Connection conn = connectionPool.take();
        if (conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return conn;
    }

    public void releaseConnection(Connection conn) {
        if (conn != null) {
            connectionPool.offer(conn);
        }
    }

    public void initializeSchema() {
        Connection conn = null;
        try {
            conn = getConnection();
            Statement stmt = conn.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS admins ("
                + "id SERIAL PRIMARY KEY,"
                + "username VARCHAR(50) UNIQUE NOT NULL,"
                + "password VARCHAR(255) NOT NULL,"
                + "full_name VARCHAR(100) NOT NULL,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS students ("
                + "id SERIAL PRIMARY KEY,"
                + "student_id VARCHAR(20) UNIQUE NOT NULL,"
                + "first_name VARCHAR(50) NOT NULL,"
                + "last_name VARCHAR(50) NOT NULL,"
                + "email VARCHAR(100) UNIQUE NOT NULL,"
                + "department VARCHAR(100) NOT NULL,"
                + "semester INTEGER NOT NULL,"
                + "phone VARCHAR(20),"
                + "enrolled_date DATE DEFAULT CURRENT_DATE,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS attendance ("
                + "id SERIAL PRIMARY KEY,"
                + "student_id VARCHAR(20) REFERENCES students(student_id) ON DELETE CASCADE,"
                + "course_name VARCHAR(100) NOT NULL,"
                + "date DATE NOT NULL,"
                + "status VARCHAR(10) NOT NULL CHECK (status IN ('PRESENT', 'ABSENT', 'LATE')),"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            stmt.execute("CREATE TABLE IF NOT EXISTS notices ("
                + "id SERIAL PRIMARY KEY,"
                + "title VARCHAR(200) NOT NULL,"
                + "content TEXT NOT NULL,"
                + "category VARCHAR(50) DEFAULT 'General',"
                + "posted_by VARCHAR(100) NOT NULL,"
                + "posted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                + "is_active BOOLEAN DEFAULT TRUE)");

            stmt.execute("INSERT INTO admins (username, password, full_name) "
                + "VALUES ('admin', 'admin123', 'System Administrator') "
                + "ON CONFLICT (username) DO NOTHING");

            stmt.close();
            System.out.println("[DB] Schema initialized successfully");
        } catch (Exception e) {
            System.err.println("[DB] Schema initialization failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            releaseConnection(conn);
        }
    }
}
