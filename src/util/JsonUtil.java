package util;

import model.Student;
import model.Attendance;
import model.Notice;

import java.text.SimpleDateFormat;
import java.util.*;

public class JsonUtil {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public static String toJson(Student s) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(s.getId()).append(",");
        sb.append("\"studentId\":\"").append(escape(s.getStudentId())).append("\",");
        sb.append("\"firstName\":\"").append(escape(s.getFirstName())).append("\",");
        sb.append("\"lastName\":\"").append(escape(s.getLastName())).append("\",");
        sb.append("\"email\":\"").append(escape(s.getEmail())).append("\",");
        sb.append("\"department\":\"").append(escape(s.getDepartment())).append("\",");
        sb.append("\"semester\":").append(s.getSemester()).append(",");
        sb.append("\"phone\":\"").append(escape(s.getPhone() != null ? s.getPhone() : "")).append("\",");
        sb.append("\"enrolledDate\":\"").append(s.getEnrolledDate() != null ? DATE_FORMAT.format(s.getEnrolledDate()) : "").append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toJson(Attendance a) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(a.getId()).append(",");
        sb.append("\"studentId\":\"").append(escape(a.getStudentId())).append("\",");
        sb.append("\"courseName\":\"").append(escape(a.getCourseName())).append("\",");
        sb.append("\"date\":\"").append(a.getDate() != null ? DATE_FORMAT.format(a.getDate()) : "").append("\",");
        sb.append("\"status\":\"").append(escape(a.getStatus())).append("\"");
        sb.append("}");
        return sb.toString();
    }

    public static String toJson(Notice n) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(n.getId()).append(",");
        sb.append("\"title\":\"").append(escape(n.getTitle())).append("\",");
        sb.append("\"content\":\"").append(escape(n.getContent())).append("\",");
        sb.append("\"category\":\"").append(escape(n.getCategory())).append("\",");
        sb.append("\"postedBy\":\"").append(escape(n.getPostedBy())).append("\",");
        sb.append("\"postedAt\":\"").append(n.getPostedAt() != null ? DATETIME_FORMAT.format(n.getPostedAt()) : "").append("\",");
        sb.append("\"active\":").append(n.isActive());
        sb.append("}");
        return sb.toString();
    }

    public static String studentsToJson(List<Student> students) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(students.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String attendanceToJson(List<Attendance> records) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < records.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(records.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String noticesToJson(List<Notice> notices) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < notices.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(toJson(notices.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    public static String successJson(String message) {
        return "{\"success\":true,\"message\":\"" + escape(message) + "\"}";
    }

    public static String errorJson(String message) {
        return "{\"success\":false,\"message\":\"" + escape(message) + "\"}";
    }

    public static String loginJson(String token, String adminName) {
        return "{\"success\":true,\"token\":\"" + escape(token) + "\",\"adminName\":\"" + escape(adminName) + "\"}";
    }

    public static String statsJson(int students, int presentToday, int notices) {
        return "{\"totalStudents\":" + students + ",\"presentToday\":" + presentToday + ",\"activeNotices\":" + notices + "}";
    }

    public static Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.trim().isEmpty()) return map;

        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        int i = 0;
        while (i < json.length()) {
            // Skip whitespace
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length()) break;

            // Find key
            if (json.charAt(i) == '"') {
                i++;
                int keyStart = i;
                while (i < json.length() && json.charAt(i) != '"') i++;
                String key = json.substring(keyStart, i);
                i++; // skip closing quote

                // Skip colon
                while (i < json.length() && json.charAt(i) != ':') i++;
                i++; // skip colon

                // Skip whitespace
                while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;

                // Find value
                String value;
                if (i < json.length() && json.charAt(i) == '"') {
                    i++; // skip opening quote
                    StringBuilder valBuilder = new StringBuilder();
                    while (i < json.length() && json.charAt(i) != '"') {
                        if (json.charAt(i) == '\\' && i + 1 < json.length()) {
                            i++;
                            char escaped = json.charAt(i);
                            if (escaped == 'n') valBuilder.append('\n');
                            else if (escaped == 't') valBuilder.append('\t');
                            else valBuilder.append(escaped);
                        } else {
                            valBuilder.append(json.charAt(i));
                        }
                        i++;
                    }
                    value = valBuilder.toString();
                    i++; // skip closing quote
                } else {
                    int valStart = i;
                    while (i < json.length() && json.charAt(i) != ',' && json.charAt(i) != '}') i++;
                    value = json.substring(valStart, i).trim();
                }

                map.put(key, value);

                // Skip comma
                while (i < json.length() && json.charAt(i) != ',' && json.charAt(i) != '}') i++;
                if (i < json.length() && json.charAt(i) == ',') i++;
            } else {
                i++;
            }
        }
        return map;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
