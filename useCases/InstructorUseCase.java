
package useCases;

import java.util.ArrayList;
import java.util.UUID;
import entities.Instructor;

public class InstructorUseCase {

    private final ArrayList<Instructor> instructors;

    public InstructorUseCase(ArrayList<Instructor> instructors) {
        this.instructors = instructors;
    }

    public ArrayList<Instructor> getAllInstructors() {
        return new ArrayList<>(instructors);
    }

    public Instructor getInstructorById(UUID id) {
        for (Instructor instructor : instructors) {
            if (instructor.getId().equals(id)) {
                return instructor;
            }
        }

        throw new IllegalArgumentException("No instructor found with ID: " + id);
    }

    public void addInstructor(Instructor instructor) {
        if (instructor == null) {
            throw new IllegalArgumentException("Instructor cannot be null.");
        }

        for (Instructor existing : instructors) {
            if (existing.getId().equals(instructor.getId())) {
                throw new IllegalArgumentException(
                        "An instructor with ID " + instructor.getId() + " already exists.");
            }
        }

        instructors.add(instructor);
    }

    public void editInstructor(Instructor updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Instructor cannot be null.");
        }

        Instructor current = getInstructorById(updated.getId());

        current.setName(updated.getName());
        current.setEmail(updated.getEmail());
        current.setPhone(updated.getPhone());
        current.setTitle(updated.getTitle());
        current.setDept(updated.getDept());
    }
}


package useCases;

import java.util.ArrayList;
import java.util.UUID;
import entities.Instructor;

public class InstructorUseCase {

    private final ArrayList<Instructor> instructors;

    public InstructorUseCase(ArrayList<Instructor> instructors) {
        this.instructors = instructors;
    }

    public ArrayList<Instructor> getAllInstructors() {
        return new ArrayList<>(instructors);
    }

    public Instructor getInstructorById(UUID id) {
        for (Instructor instructor : instructors) {
            if (instructor.getId().equals(id)) {
                return instructor;
            }
        }

        throw new IllegalArgumentException("No instructor found with ID: " + id);
    }

    public void addInstructor(Instructor instructor) {
        if (instructor == null) {
            throw new IllegalArgumentException("Instructor cannot be null.");
        }

        for (Instructor existing : instructors) {
            if (existing.getId().equals(instructor.getId())) {
                throw new IllegalArgumentException(
                        "An instructor with ID " + instructor.getId() + " already exists.");
            }
        }

        instructors.add(instructor);
    }

    public void editInstructor(Instructor updated) {
        if (updated == null) {
            throw new IllegalArgumentException("Instructor cannot be null.");
        }

        Instructor current = getInstructorById(updated.getId());

        current.setName(updated.getName());
        current.setEmail(updated.getEmail());
        current.setPhone(updated.getPhone());
        current.setTitle(updated.getTitle());
        current.setDept(updated.getDept());
    }
}

