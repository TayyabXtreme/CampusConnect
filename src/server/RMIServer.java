package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import controller.rmi.*;
import model.dao.DatabaseConnection;

public class RMIServer {
    public static void main(String[] args) {
        try {
            System.out.println("===========================================");
            System.out.println("   CampusConnect RMI Server Starting...    ");
            System.out.println("===========================================");

            // Initialize database and schema
            System.out.println("[Server] Connecting to database...");
            DatabaseConnection.getInstance().initializeSchema();

            // Create RMI registry on port 1099
            Registry registry = LocateRegistry.createRegistry(1099);
            System.out.println("[Server] RMI Registry created on port 1099");

            // Create and bind services
            StudentService studentService = new StudentServiceImpl();
            registry.rebind("StudentService", studentService);
            System.out.println("[Server] StudentService bound");

            AttendanceService attendanceService = new AttendanceServiceImpl();
            registry.rebind("AttendanceService", attendanceService);
            System.out.println("[Server] AttendanceService bound");

            NoticeService noticeService = new NoticeServiceImpl();
            registry.rebind("NoticeService", noticeService);
            System.out.println("[Server] NoticeService bound");

            AuthService authService = new AuthServiceImpl();
            registry.rebind("AuthService", authService);
            System.out.println("[Server] AuthService bound");

            System.out.println("===========================================");
            System.out.println("   CampusConnect RMI Server is RUNNING     ");
            System.out.println("   Port: 1099                              ");
            System.out.println("   Services: Student, Attendance,          ");
            System.out.println("             Notice, Auth                   ");
            System.out.println("===========================================");
            System.out.println("[Server] Waiting for client connections...");

        } catch (Exception e) {
            System.err.println("[Server] Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
