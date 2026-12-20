package system;

import entities.Adminstrator;
import entities.Assessment;
import entities.Course;
import entities.Enrollment;
import entities.Instructor;
import entities.Person;
import entities.Student;
import enums.AcademicTitle;
import enums.AssessmentType;
import enums.Grade;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

/** Reads and writes the complete system as a UTF-8 CSV file. */
public final class GradingStore {
    private GradingStore() {}

    public static Path defaultPath() {
        String override = System.getProperty("grading.data.path");
        return override == null
                ? Path.of(System.getProperty("user.dir"), "grading-system.csv")
                : Path.of(override);
    }

    public static void save(GradingSystem system, Path path) throws IOException {
        Properties p = new Properties();
        p.setProperty("format", "1");
        ArrayList<Adminstrator> admins = system.getAdministrators();
        ArrayList<Instructor> instructors = system.getInstructors();
        ArrayList<Course> courses = system.getCourses();
        ArrayList<Student> students = system.getStudents();
        p.setProperty("admins", "" + admins.size());
        for (int i = 0; i < admins.size(); i++) {
            writePerson(p, "admin." + i + ".", admins.get(i));
        }
        p.setProperty("instructors", "" + instructors.size());
        for (int i = 0; i < instructors.size(); i++) {
            Instructor instructor = instructors.get(i);
            String key = "instructor." + i + ".";
            writePerson(p, key, instructor);
            p.setProperty(key + "title", instructor.getTitle().name());
            p.setProperty(key + "dept", instructor.getDept());
        }
        p.setProperty("courses", "" + courses.size());
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            String key = "course." + i + ".";
            p.setProperty(key + "code", course.getCourseCode());
            p.setProperty(key + "title", course.getCourseTitle());
            p.setProperty(key + "hours", "" + course.getCreditHours());
            if (course.getInstructor() != null) {
                p.setProperty(key + "instructor", course.getInstructor().getId().toString());
            }
            ArrayList<Assessment> assessments = course.getAllAssessments();
            p.setProperty(key + "assessments", "" + assessments.size());
            for (int j = 0; j < assessments.size(); j++) {
                Assessment a = assessments.get(j);
                String ak = key + "assessment." + j + ".";
                p.setProperty(ak + "title", a.getTitle());
                p.setProperty(ak + "weight", "" + a.getWeight());
                p.setProperty(ak + "deadline", a.getDeadline().toString());
                p.setProperty(ak + "type", a.getType().name());
            }
        }
        p.setProperty("students", "" + students.size());
        for (int i = 0; i < students.size(); i++) {
            Student student = students.get(i);
            String key = "student." + i + ".";
            writePerson(p, key, student);
            p.setProperty(key + "year", "" + student.getGradYear());
            p.setProperty(key + "payCode", student.getPayCode().toString());
            ArrayList<Enrollment> enrollments = student.getEnrollments();
            p.setProperty(key + "enrollments", "" + enrollments.size());
            for (int j = 0; j < enrollments.size(); j++) {
                Enrollment e = enrollments.get(j);
                String ek = key + "enrollment." + j + ".";
                p.setProperty(ek + "id", e.getEnrollmentID().toString());
                p.setProperty(ek + "course", e.getCourse().getCourseCode());
                p.setProperty(ek + "date", e.getDate().toString());
                p.setProperty(ek + "deadline", e.getWithdrawDeadline().toString());
                p.setProperty(ek + "status", e.getEnrollmentStatus());
                p.setProperty(ek + "grade", e.getGrade() == null ? "" : e.getGrade().name());
                ArrayList<Assessment> assessments = e.getCourse().getAllAssessments();
                for (int k = 0; k < assessments.size(); k++) {
                    Grade grade = e.getAssessmentGrade(assessments.get(k));
                    if (grade != null) {
                        p.setProperty(ek + "assessmentGrade." + k, grade.name());
                    }
                }
            }
        }
        Path absolute = path.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temp = Files.createTempFile(absolute.getParent(), "grading-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                GradingCsv.write(p, writer);
            }
            try {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static GradingSystem load(Path path) throws IOException {
        Properties p;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            p = GradingCsv.read(reader);
        }
        try {
            if (!"1".equals(required(p, "format"))) {
                throw new IllegalArgumentException("Unsupported file format");
            }
            GradingSystem system = new GradingSystem();
            Map<UUID, Instructor> instructors = new LinkedHashMap<>();
            Map<String, Course> courses = new LinkedHashMap<>();
            for (int i = 0; i < count(p, "admins"); i++) {
                String k = "admin." + i + ".";
                Adminstrator a = new Adminstrator(required(p, k + "name"), required(p, k + "email"),
                        required(p, k + "phone"), "temporary");
                identity(p, k, a);
                system.addAdministrator(a);
            }
            for (int i = 0; i < count(p, "instructors"); i++) {
                String k = "instructor." + i + ".";
                Instructor instructor = new Instructor(required(p, k + "name"), required(p, k + "email"),
                        required(p, k + "phone"), "temporary", AcademicTitle.valueOf(required(p, k + "title")),
                        required(p, k + "dept"));
                identity(p, k, instructor);
                system.getInstructorUseCase().addInstructor(instructor);
                instructors.put(instructor.getId(), instructor);
            }
            for (int i = 0; i < count(p, "courses"); i++) {
                String k = "course." + i + ".";
                Course course = new Course(required(p, k + "code"), required(p, k + "title"), null,
                        Integer.parseInt(required(p, k + "hours")));
                for (int j = 0; j < count(p, k + "assessments"); j++) {
                    String a = k + "assessment." + j + ".";
                    course.addAssessment(new Assessment(required(p, a + "title"),
                            Double.parseDouble(required(p, a + "weight")),
                            LocalDate.parse(required(p, a + "deadline")),
                            AssessmentType.valueOf(required(p, a + "type"))));
                }
                if (p.containsKey(k + "instructor")) {
                    Instructor instructor = instructors.get(UUID.fromString(required(p, k + "instructor")));
                    if (instructor == null) {
                        throw new IllegalArgumentException("Unknown instructor");
                    }
                    course.setInstructor(instructor);
                    instructor.addCourse(course);
                }
                system.getCourseUseCase().addCourse(course);
                courses.put(course.getCourseCode(), course);
            }
            for (int i = 0; i < count(p, "students"); i++) {
                String k = "student." + i + ".";
                Student student = new Student(required(p, k + "name"), required(p, k + "email"),
                        required(p, k + "phone"), "temporary", Integer.parseInt(required(p, k + "year")));
                identity(p, k, student);
                student.restorePayCode(UUID.fromString(required(p, k + "payCode")));
                for (int j = 0; j < count(p, k + "enrollments"); j++) {
                    String e = k + "enrollment." + j + ".";
                    Course course = courses.get(required(p, e + "course"));
                    if (course == null) {
                        throw new IllegalArgumentException("Unknown course");
                    }
                    Map<Assessment, Grade> grades = new LinkedHashMap<>();
                    ArrayList<Assessment> assessments = course.getAllAssessments();
                    for (int n = 0; n < assessments.size(); n++) {
                        String gradeKey = e + "assessmentGrade." + n;
                        if (p.containsKey(gradeKey)) {
                            grades.put(assessments.get(n), Grade.valueOf(required(p, gradeKey)));
                        }
                    }
                    String savedGrade = p.getProperty(e + "grade", "");
                    Grade grade = savedGrade.isEmpty() ? null : Grade.valueOf(savedGrade);
                    student.restoreEnrollment(course, UUID.fromString(required(p, e + "id")),
                            LocalDate.parse(required(p, e + "date")), LocalDate.parse(required(p, e + "deadline")),
                            required(p, e + "status"), grades, grade);
                }
                system.getStudentUseCase().addStudent(student);
            }
            return system;
        } catch (RuntimeException ex) {
            throw new IOException("Invalid grading data in " + path + ": " + ex.getMessage(), ex);
        }
    }

    private static void writePerson(Properties p, String k, Person person) {
        p.setProperty(k + "id", person.getId().toString());
        p.setProperty(k + "name", person.getName());
        p.setProperty(k + "email", person.getEmail());
        p.setProperty(k + "phone", person.getPhone());
        p.setProperty(k + "password", person.getPassword());
    }

    private static void identity(Properties p, String k, Person person) {
        UUID id = UUID.fromString(required(p, k + "id"));
        person.restoreIdentity(id, required(p, k + "password"));
    }

    private static String required(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing " + key);
        }
        return value;
    }

    private static int count(Properties p, String key) {
        int count = Integer.parseInt(required(p, key));
        if (count < 0 || count > 100000) {
            throw new IllegalArgumentException("Invalid count " + key);
        }
        return count;
    }
}
