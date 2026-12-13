package useCases;

import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;

import entities.Student;
import exceptions.StudentNotFoundException;

public class StudentUseCase {
    private final ArrayList<Student> students;   // the same list object GradingSystem owns

    public StudentUseCase(ArrayList<Student> students) {
        this.students = Objects.requireNonNull(students, "students is null");
    }

    public Student getStudentById(UUID id) {
        for (Student s : students) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        throw new StudentNotFoundException("Student not found: " + id);
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        for (Student s : students) {
            if (s.getId().equals(student.getId())) {
                throw new IllegalArgumentException("Student already exists: " + student.getId());
            }
        }
        students.add(student);
    }

    // the stored student with the same id is replaced by the one passed in
    public void editStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null");
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equals(student.getId())) {
                students.set(i, student);
                return;
            }
        }
        throw new StudentNotFoundException("Student not found: " + student.getId());
    }
}