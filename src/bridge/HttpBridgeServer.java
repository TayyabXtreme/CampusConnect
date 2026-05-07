package bridge;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import controller.rmi.*;
import model.Student;
import model.Attendance;
import model.Notice;
import util.JsonUtil;
import util.CsvParser;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.Executors;

public class HttpBridgeServer {
    private static final int HTTP_PORT = 8080;
    private static StudentService studentService;
    private static AttendanceService attendanceService;
    private static NoticeService noticeService;
    private static AuthService authService;

    public static void main(String[] args) {
        try {
            System.out.println("===========================================");
            System.out.println("   CampusConnect HTTP Bridge Starting...   ");
            System.out.println("===========================================");

            // Connect to RMI server
            connectToRMI();

            // Start HTTP server
            HttpServer server = HttpServer.create(new InetSocketAddress(HTTP_PORT), 0);

            // API endpoints
            server.createContext("/api/auth/login", new AuthLoginHandler());
            server.createContext("/api/auth/logout", new AuthLogoutHandler());
            server.createContext("/api/auth/validate", new AuthValidateHandler());
            server.createContext("/api/students/upload", new StudentUploadHandler());
            server.createContext("/api/students", new StudentHandler());
            server.createContext("/api/attendance/upload", new AttendanceUploadHandler());
            server.createContext("/api/attendance", new AttendanceHandler());
            server.createContext("/api/notices", new NoticeHandler());
            server.createContext("/api/stats", new StatsHandler());

            // Static file serving
            server.createContext("/", new StaticFileHandler());

            server.setExecutor(Executors.newFixedThreadPool(10));
            server.start();

            System.out.println("===========================================");
            System.out.println("   HTTP Bridge Server is RUNNING           ");
            System.out.println("   URL: http://localhost:" + HTTP_PORT + "        ");
            System.out.println("===========================================");
            System.out.println("[Bridge] Open browser at http://localhost:" + HTTP_PORT);

        } catch (Exception e) {
            System.err.println("[Bridge] Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void connectToRMI() throws Exception {
        System.out.println("[Bridge] Connecting to RMI server...");
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        studentService = (StudentService) registry.lookup("StudentService");
        attendanceService = (AttendanceService) registry.lookup("AttendanceService");
        noticeService = (NoticeService) registry.lookup("NoticeService");
        authService = (AuthService) registry.lookup("AuthService");
        System.out.println("[Bridge] Connected to all RMI services");
    }

    private static void sendResponse(HttpExchange exchange, int code, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        byte[] bytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        return sb.toString();
    }

    private static String getPathParam(HttpExchange exchange) {
        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");
        if (parts.length > 3) {
            return parts[parts.length - 1];
        }
        return null;
    }

    // ==================== AUTH HANDLERS ====================

    static class AuthLoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            try {
                String body = readRequestBody(exchange);
                Map<String, String> data = JsonUtil.parseJson(body);
                String username = data.get("username");
                String password = data.get("password");

                String token = authService.login(username, password);
                if (token != null) {
                    String adminName = authService.getAdminName(token);
                    sendResponse(exchange, 200, JsonUtil.loginJson(token, adminName));
                } else {
                    sendResponse(exchange, 401, JsonUtil.errorJson("Invalid credentials"));
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error: " + e.getMessage()));
            }
        }
    }

    static class AuthLogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            try {
                String token = exchange.getRequestHeaders().getFirst("Authorization");
                if (token != null) {
                    authService.logout(token);
                }
                sendResponse(exchange, 200, JsonUtil.successJson("Logged out"));
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error"));
            }
        }
    }

    static class AuthValidateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            try {
                String token = exchange.getRequestHeaders().getFirst("Authorization");
                boolean valid = authService.validateSession(token);
                if (valid) {
                    String name = authService.getAdminName(token);
                    sendResponse(exchange, 200, JsonUtil.loginJson(token, name));
                } else {
                    sendResponse(exchange, 401, JsonUtil.errorJson("Invalid session"));
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error"));
            }
        }
    }

    // ==================== STUDENT HANDLERS ====================

    static class StudentHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }

            String method = exchange.getRequestMethod();
            String param = getPathParam(exchange);
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();

            try {
                switch (method) {
                    case "GET":
                        if (query != null && query.startsWith("search=")) {
                            String searchQuery = java.net.URLDecoder.decode(query.substring(7), "UTF-8");
                            List<Student> results = studentService.searchStudents(searchQuery);
                            sendResponse(exchange, 200, JsonUtil.studentsToJson(results));
                        } else if (param != null && !path.equals("/api/students")) {
                            Student student = studentService.getStudentById(param);
                            if (student != null) {
                                sendResponse(exchange, 200, JsonUtil.toJson(student));
                            } else {
                                sendResponse(exchange, 404, JsonUtil.errorJson("Student not found"));
                            }
                        } else {
                            List<Student> students = studentService.getAllStudents();
                            sendResponse(exchange, 200, JsonUtil.studentsToJson(students));
                        }
                        break;

                    case "POST":
                        String body = readRequestBody(exchange);
                        Map<String, String> data = JsonUtil.parseJson(body);
                        Student newStudent = new Student(
                            data.get("studentId"),
                            data.get("firstName"),
                            data.get("lastName"),
                            data.get("email"),
                            data.get("department"),
                            Integer.parseInt(data.getOrDefault("semester", "1")),
                            data.get("phone")
                        );
                        boolean added = studentService.addStudent(newStudent);
                        if (added) {
                            sendResponse(exchange, 201, JsonUtil.successJson("Student added successfully"));
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Failed to add student"));
                        }
                        break;

                    case "PUT":
                        String updateBody = readRequestBody(exchange);
                        Map<String, String> updateData = JsonUtil.parseJson(updateBody);
                        Student updateStudent = new Student(
                            updateData.get("studentId"),
                            updateData.get("firstName"),
                            updateData.get("lastName"),
                            updateData.get("email"),
                            updateData.get("department"),
                            Integer.parseInt(updateData.getOrDefault("semester", "1")),
                            updateData.get("phone")
                        );
                        boolean updated = studentService.updateStudent(updateStudent);
                        if (updated) {
                            sendResponse(exchange, 200, JsonUtil.successJson("Student updated successfully"));
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Failed to update student"));
                        }
                        break;

                    case "DELETE":
                        if (param != null) {
                            boolean deleted = studentService.deleteStudent(param);
                            if (deleted) {
                                sendResponse(exchange, 200, JsonUtil.successJson("Student deleted successfully"));
                            } else {
                                sendResponse(exchange, 400, JsonUtil.errorJson("Failed to delete student"));
                            }
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Student ID required"));
                        }
                        break;

                    default:
                        sendResponse(exchange, 405, JsonUtil.errorJson("Method not allowed"));
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error: " + e.getMessage()));
            }
        }
    }

    // ==================== STUDENT CSV UPLOAD HANDLER ====================

    static class StudentUploadHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, JsonUtil.errorJson("Method not allowed"));
                return;
            }
            try {
                String body = readMultipartBody(exchange);
                String csvContent = extractCsvContent(body, exchange.getRequestHeaders().getFirst("Content-Type"));
                List<Student> students = CsvParser.parseStudents(csvContent);
                if (students.isEmpty()) {
                    sendResponse(exchange, 400, JsonUtil.errorJson("No valid student records found in file"));
                    return;
                }
                int added = studentService.bulkAddStudents(students);
                sendResponse(exchange, 200,
                    "{\"success\":true,\"message\":\"Imported " + added + " of " + students.size() + " students\",\"imported\":" + added + ",\"total\":" + students.size() + "}");
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Upload error: " + e.getMessage()));
            }
        }
    }

    // ==================== ATTENDANCE CSV UPLOAD HANDLER ====================

    static class AttendanceUploadHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, JsonUtil.errorJson("Method not allowed"));
                return;
            }
            try {
                String body = readMultipartBody(exchange);
                String csvContent = extractCsvContent(body, exchange.getRequestHeaders().getFirst("Content-Type"));
                List<Attendance> records = CsvParser.parseAttendance(csvContent);
                if (records.isEmpty()) {
                    sendResponse(exchange, 400, JsonUtil.errorJson("No valid attendance records found in file"));
                    return;
                }
                int marked = attendanceService.bulkMarkAttendance(records);
                sendResponse(exchange, 200,
                    "{\"success\":true,\"message\":\"Imported " + marked + " of " + records.size() + " attendance records\",\"imported\":" + marked + ",\"total\":" + records.size() + "}");
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Upload error: " + e.getMessage()));
            }
        }
    }

    private static String readMultipartBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int bytesRead;
        while ((bytesRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        is.close();
        return buffer.toString("UTF-8");
    }

    private static String extractCsvContent(String body, String contentType) {
        if (contentType != null && contentType.contains("multipart/form-data")) {
            String boundary = "--" + contentType.split("boundary=")[1].trim();
            String[] parts = body.split(boundary);
            for (String part : parts) {
                if (part.contains("filename=")) {
                    int headerEnd = part.indexOf("\r\n\r\n");
                    if (headerEnd == -1) headerEnd = part.indexOf("\n\n");
                    if (headerEnd != -1) {
                        String content = part.substring(headerEnd + 4).trim();
                        if (content.endsWith("--")) {
                            content = content.substring(0, content.length() - 2).trim();
                        }
                        return content;
                    }
                }
            }
        }
        return body;
    }

    // ==================== ATTENDANCE HANDLERS ====================

    static class AttendanceHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }

            String method = exchange.getRequestMethod();
            String param = getPathParam(exchange);
            String path = exchange.getRequestURI().getPath();
            String query = exchange.getRequestURI().getQuery();

            try {
                switch (method) {
                    case "GET":
                        if (query != null && query.startsWith("student=")) {
                            String studentId = java.net.URLDecoder.decode(query.substring(8), "UTF-8");
                            List<Attendance> records = attendanceService.getAttendanceByStudent(studentId);
                            sendResponse(exchange, 200, JsonUtil.attendanceToJson(records));
                        } else if (query != null && query.startsWith("course=")) {
                            String course = java.net.URLDecoder.decode(query.substring(7), "UTF-8");
                            List<Attendance> records = attendanceService.getAttendanceByCourse(course);
                            sendResponse(exchange, 200, JsonUtil.attendanceToJson(records));
                        } else {
                            List<Attendance> all = attendanceService.getAllAttendance();
                            sendResponse(exchange, 200, JsonUtil.attendanceToJson(all));
                        }
                        break;

                    case "POST":
                        String body = readRequestBody(exchange);
                        Map<String, String> data = JsonUtil.parseJson(body);
                        Attendance attendance = new Attendance();
                        attendance.setStudentId(data.get("studentId"));
                        attendance.setCourseName(data.get("courseName"));
                        attendance.setStatus(data.get("status"));
                        String dateStr = data.get("date");
                        if (dateStr != null && !dateStr.isEmpty()) {
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                            attendance.setDate(sdf.parse(dateStr));
                        } else {
                            attendance.setDate(new Date());
                        }
                        boolean marked = attendanceService.markAttendance(attendance);
                        if (marked) {
                            sendResponse(exchange, 201, JsonUtil.successJson("Attendance marked successfully"));
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Failed to mark attendance"));
                        }
                        break;

                    case "DELETE":
                        if (param != null) {
                            boolean deleted = attendanceService.deleteAttendance(Integer.parseInt(param));
                            if (deleted) {
                                sendResponse(exchange, 200, JsonUtil.successJson("Attendance record deleted"));
                            } else {
                                sendResponse(exchange, 400, JsonUtil.errorJson("Failed to delete"));
                            }
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("ID required"));
                        }
                        break;

                    default:
                        sendResponse(exchange, 405, JsonUtil.errorJson("Method not allowed"));
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error: " + e.getMessage()));
            }
        }
    }

    // ==================== NOTICE HANDLERS ====================

    static class NoticeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }

            String method = exchange.getRequestMethod();
            String param = getPathParam(exchange);

            try {
                switch (method) {
                    case "GET":
                        List<Notice> notices = noticeService.getAllNotices();
                        sendResponse(exchange, 200, JsonUtil.noticesToJson(notices));
                        break;

                    case "POST":
                        String body = readRequestBody(exchange);
                        Map<String, String> data = JsonUtil.parseJson(body);
                        Notice notice = new Notice(
                            data.get("title"),
                            data.get("content"),
                            data.getOrDefault("category", "General"),
                            data.getOrDefault("postedBy", "Admin")
                        );
                        boolean added = noticeService.addNotice(notice);
                        if (added) {
                            sendResponse(exchange, 201, JsonUtil.successJson("Notice posted successfully"));
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Failed to post notice"));
                        }
                        break;

                    case "PUT":
                        String updateBody = readRequestBody(exchange);
                        Map<String, String> updateData = JsonUtil.parseJson(updateBody);
                        Notice updateNotice = new Notice();
                        updateNotice.setId(Integer.parseInt(updateData.get("id")));
                        updateNotice.setTitle(updateData.get("title"));
                        updateNotice.setContent(updateData.get("content"));
                        updateNotice.setCategory(updateData.getOrDefault("category", "General"));
                        boolean updated = noticeService.updateNotice(updateNotice);
                        if (updated) {
                            sendResponse(exchange, 200, JsonUtil.successJson("Notice updated successfully"));
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("Failed to update notice"));
                        }
                        break;

                    case "DELETE":
                        if (param != null) {
                            boolean deleted = noticeService.deleteNotice(Integer.parseInt(param));
                            if (deleted) {
                                sendResponse(exchange, 200, JsonUtil.successJson("Notice deleted"));
                            } else {
                                sendResponse(exchange, 400, JsonUtil.errorJson("Failed to delete notice"));
                            }
                        } else {
                            sendResponse(exchange, 400, JsonUtil.errorJson("ID required"));
                        }
                        break;

                    default:
                        sendResponse(exchange, 405, JsonUtil.errorJson("Method not allowed"));
                }
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error: " + e.getMessage()));
            }
        }
    }

    // ==================== STATS HANDLER ====================

    static class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 200, "");
                return;
            }
            try {
                int students = studentService.getStudentCount();
                int present = attendanceService.getTodayPresentCount();
                int notices = noticeService.getActiveNoticeCount();
                sendResponse(exchange, 200, JsonUtil.statsJson(students, present, notices));
            } catch (Exception e) {
                sendResponse(exchange, 500, JsonUtil.errorJson("Server error: " + e.getMessage()));
            }
        }
    }

    // ==================== STATIC FILE HANDLER ====================

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            File file = new File("web" + path);
            if (!file.exists() || file.isDirectory()) {
                String notFound = "<html><body><h1>404 Not Found</h1></body></html>";
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(404, notFound.length());
                exchange.getResponseBody().write(notFound.getBytes());
                exchange.getResponseBody().close();
                return;
            }

            String contentType = getContentType(path);
            exchange.getResponseHeaders().set("Content-Type", contentType);

            byte[] fileBytes = Files.readAllBytes(file.toPath());
            exchange.sendResponseHeaders(200, fileBytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(fileBytes);
            os.close();
        }

        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".ico")) return "image/x-icon";
            return "text/plain";
        }
    }
}
