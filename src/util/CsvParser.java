package util;

import model.Student;
import model.Attendance;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {

    public static List<Student> parseStudents(String csvContent) {
        List<Student> students = new ArrayList<>();
        String[] lines = csvContent.split("\n");

        // Skip header row
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] fields = parseCsvLine(line);
            if (fields.length >= 5) {
                try {
                    Student s = new Student();
                    s.setStudentId(fields[0].trim());
                    s.setFirstName(fields[1].trim());
                    s.setLastName(fields[2].trim());
                    s.setEmail(fields[3].trim());
                    s.setDepartment(fields[4].trim());
                    s.setSemester(fields.length > 5 ? Integer.parseInt(fields[5].trim()) : 1);
                    s.setPhone(fields.length > 6 ? fields[6].trim() : "");
                    students.add(s);
                } catch (Exception e) {
                    System.err.println("[CSV] Skipping invalid row " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        return students;
    }

    public static List<Attendance> parseAttendance(String csvContent) {
        List<Attendance> records = new ArrayList<>();
        String[] lines = csvContent.split("\n");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // Skip header row
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] fields = parseCsvLine(line);
            if (fields.length >= 4) {
                try {
                    Attendance a = new Attendance();
                    a.setStudentId(fields[0].trim());
                    a.setCourseName(fields[1].trim());
                    a.setDate(sdf.parse(fields[2].trim()));
                    String status = fields[3].trim().toUpperCase();
                    if (!status.equals("PRESENT") && !status.equals("ABSENT") && !status.equals("LATE")) {
                        status = "PRESENT";
                    }
                    a.setStatus(status);
                    records.add(a);
                } catch (Exception e) {
                    System.err.println("[CSV] Skipping invalid row " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        return records;
    }

    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
