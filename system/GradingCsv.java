package system;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Converts the system's records to and from a single UTF-8 CSV file. */
final class GradingCsv {
    private static final List<String> COLUMNS = Arrays.asList(
            "record_type", "index", "parent_index", "child_index", "id", "name",
            "email", "phone", "password", "title", "department", "graduation_year",
            "pay_code", "course_code", "credit_hours", "instructor_id", "type",
            "weight", "deadline", "date", "withdraw_deadline", "status", "grade");

    private GradingCsv() {}

    static void write(Properties properties, Writer writer) throws IOException {
        writeRow(writer, COLUMNS);
        writeRecords(writer, properties, "admin", "admins", PERSON);
        writeRecords(writer, properties, "instructor", "instructors", INSTRUCTOR);
        int courses = count(properties, "courses");
        for (int i = 0; i < courses; i++) {
            String prefix = "course." + i + ".";
            writeRecord(writer, properties, "course", i, null, null, prefix, COURSE);
            int assessments = count(properties, prefix + "assessments");
            for (int j = 0; j < assessments; j++) {
                writeRecord(writer, properties, "assessment", j, i, null,
                        prefix + "assessment." + j + ".", ASSESSMENT);
            }
        }
        int students = count(properties, "students");
        for (int i = 0; i < students; i++) {
            String prefix = "student." + i + ".";
            writeRecord(writer, properties, "student", i, null, null, prefix, STUDENT);
            int enrollments = count(properties, prefix + "enrollments");
            for (int j = 0; j < enrollments; j++) {
                String enrollment = prefix + "enrollment." + j + ".";
                writeRecord(writer, properties, "enrollment", j, i, null, enrollment, ENROLLMENT);
                String courseCode = properties.getProperty(enrollment + "course");
                int courseIndex = findCourse(properties, courseCode);
                int assessments = count(properties, "course." + courseIndex + ".assessments");
                for (int k = 0; k < assessments; k++) {
                    String grade = properties.getProperty(enrollment + "assessmentGrade." + k);
                    if (grade != null) {
                        List<String> row = emptyRow("assessment_grade", j, i, k);
                        row.set(COLUMNS.indexOf("grade"), grade);
                        writeRow(writer, row);
                    }
                }
            }
        }
    }

    private static final String[] PERSON = {"id", "id", "name", "name", "email", "email",
            "phone", "phone", "password", "password"};
    private static final String[] INSTRUCTOR = {"id", "id", "name", "name", "email", "email",
            "phone", "phone", "password", "password", "title", "title", "department", "dept"};
    private static final String[] STUDENT = {"id", "id", "name", "name", "email", "email",
            "phone", "phone", "password", "password", "graduation_year", "year", "pay_code", "payCode"};
    private static final String[] COURSE = {"course_code", "code", "title", "title",
            "credit_hours", "hours", "instructor_id", "instructor"};
    private static final String[] ASSESSMENT = {"title", "title", "type", "type",
            "weight", "weight", "deadline", "deadline"};
    private static final String[] ENROLLMENT = {"id", "id", "course_code", "course",
            "date", "date", "withdraw_deadline", "deadline", "status", "status", "grade", "grade"};

    private static void writeRecords(Writer writer, Properties properties, String type,
            String totalKey, String[] fields) throws IOException {
        for (int i = 0; i < count(properties, totalKey); i++) {
            writeRecord(writer, properties, type, i, null, null, type + "." + i + ".", fields);
        }
    }

    private static void writeRecord(Writer writer, Properties properties, String type, int index,
            Integer parent, Integer child, String prefix, String[] fields) throws IOException {
        List<String> row = emptyRow(type, index, parent, child);
        for (int i = 0; i < fields.length; i += 2) {
            row.set(COLUMNS.indexOf(fields[i]), properties.getProperty(prefix + fields[i + 1], ""));
        }
        writeRow(writer, row);
    }

    private static List<String> emptyRow(String type, int index, Integer parent, Integer child) {
        List<String> row = new ArrayList<>();
        for (int i = 0; i < COLUMNS.size(); i++) {
            row.add("");
        }
        row.set(0, type);
        row.set(1, "" + index);
        row.set(2, parent == null ? "" : parent.toString());
        row.set(3, child == null ? "" : child.toString());
        return row;
    }

    private static int findCourse(Properties p, String code) throws IOException {
        for (int i = 0; i < count(p, "courses"); i++) {
            if (code.equals(p.getProperty("course." + i + ".code"))) {
                return i;
            }
        }
        throw new IOException("Unknown course: " + code);
    }

    private static int count(Properties p, String key) {
        return Integer.parseInt(p.getProperty(key, "0"));
    }

    static Properties read(Reader reader) throws IOException {
        List<List<String>> rows = readRows(reader);
        if (rows.isEmpty() || !rows.get(0).equals(COLUMNS)) {
            throw new IOException("Invalid CSV header.");
        }
        Properties p = new Properties();
        p.setProperty("format", "1");
        Map<String, Integer> counts = new LinkedHashMap<>();
        Set<String> seen = new HashSet<>();
        for (int n = 1; n < rows.size(); n++) {
            List<String> row = rows.get(n);
            if (row.size() != COLUMNS.size()) {
                throw new IOException("Invalid CSV column count on row " + (n + 1));
            }
            String type = row.get(0);
            int index = index(row.get(1));
            int parent = row.get(2).isEmpty() ? -1 : index(row.get(2));
            int child = row.get(3).isEmpty() ? -1 : index(row.get(3));
            String identity = type + ":" + parent + ":" + index + ":" + child;
            if (!seen.add(identity)) {
                throw new IOException("Duplicate CSV record on row " + (n + 1));
            }
            switch (type) {
                case "admin", "instructor", "student", "course" -> {
                    if (parent != -1 || child != -1) throw new IOException("Unexpected parent index.");
                    String prefix = type + "." + index + ".";
                    String total = switch (type) {
                        case "admin" -> "admins";
                        case "instructor" -> "instructors";
                        case "student" -> "students";
                        default -> "courses";
                    };
                    updateCount(counts, total, index);
                    if (type.equals("course")) p.setProperty(prefix + "assessments", "0");
                    if (type.equals("student")) p.setProperty(prefix + "enrollments", "0");
                    readFields(p, row, prefix, switch (type) {
                        case "admin" -> PERSON;
                        case "instructor" -> INSTRUCTOR;
                        case "student" -> STUDENT;
                        default -> COURSE;
                    });
                }
                case "assessment" -> {
                    if (parent < 0 || child != -1) throw new IOException("Invalid assessment index.");
                    String prefix = "course." + parent + ".";
                    updateCount(counts, prefix + "assessments", index);
                    readFields(p, row, prefix + "assessment." + index + ".", ASSESSMENT);
                }
                case "enrollment" -> {
                    if (parent < 0 || child != -1) throw new IOException("Invalid enrollment index.");
                    String prefix = "student." + parent + ".";
                    updateCount(counts, prefix + "enrollments", index);
                    readFields(p, row, prefix + "enrollment." + index + ".", ENROLLMENT);
                }
                case "assessment_grade" -> {
                    if (parent < 0 || child < 0) throw new IOException("Invalid assessment grade index.");
                    p.setProperty("student." + parent + ".enrollment." + index + ".assessmentGrade." + child,
                            row.get(COLUMNS.indexOf("grade")));
                }
                default -> throw new IOException("Unknown CSV record type: " + type);
            }
        }
        for (String key : Arrays.asList("admins", "instructors", "students", "courses")) {
            p.setProperty(key, "" + counts.getOrDefault(key, 0));
        }
        counts.forEach((key, value) -> p.setProperty(key, value.toString()));
        return p;
    }

    private static void readFields(Properties p, List<String> row, String prefix, String[] fields) {
        for (int i = 0; i < fields.length; i += 2) {
            String value = row.get(COLUMNS.indexOf(fields[i]));
            if (!value.isEmpty() || !fields[i + 1].equals("instructor")) {
                p.setProperty(prefix + fields[i + 1], value);
            }
        }
    }

    private static int index(String value) throws IOException {
        try {
            int index = Integer.parseInt(value);
            if (index < 0 || index >= 100000) throw new NumberFormatException();
            return index;
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid CSV index: " + value, ex);
        }
    }

    private static void updateCount(Map<String, Integer> counts, String key, int index) {
        counts.merge(key, index + 1, Math::max);
    }

    private static void writeRow(Writer writer, List<String> row) throws IOException {
        for (int i = 0; i < row.size(); i++) {
            if (i > 0) writer.write(',');
            String value = row.get(i);
            if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                    || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
                writer.write('"');
                writer.write(value.replace("\"", "\"\""));
                writer.write('"');
            } else {
                writer.write(value);
            }
        }
        writer.write("\r\n");
    }

    private static List<List<String>> readRows(Reader reader) throws IOException {
        java.io.PushbackReader input = new java.io.PushbackReader(reader, 1);
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closed = false;
        int ch;
        while ((ch = input.read()) != -1) {
            if (quoted) {
                if (ch == '"') {
                    int next = input.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        quoted = false;
                        closed = true;
                        if (next != -1) input.unread(next);
                    }
                } else {
                    field.append((char) ch);
                }
            } else if (ch == '"' && field.length() == 0 && !closed) {
                quoted = true;
            } else if (ch == ',' || ch == '\n' || ch == '\r') {
                row.add(field.toString());
                field.setLength(0);
                closed = false;
                if (ch != ',') {
                    if (ch == '\r') {
                        int next = input.read();
                        if (next != '\n' && next != -1) input.unread(next);
                    }
                    rows.add(row);
                    row = new ArrayList<>();
                }
            } else {
                if (closed || ch == '"') throw new IOException("Invalid CSV quoting.");
                field.append((char) ch);
            }
        }
        if (quoted) throw new IOException("Unclosed CSV field.");
        if (closed || field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
