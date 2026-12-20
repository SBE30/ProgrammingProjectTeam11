package ui;

import entities.Adminstrator;
import entities.Course;
import entities.Instructor;
import entities.Student;
import enums.AcademicTitle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import system.GradingSystem;

/** Dashboard for the administrator using the shared grading system. */
public class AdminView {
    private final GradingSystem system;
    private final Stage stage;
    private final Adminstrator administrator;
    private final TableView<Course> coursesTable = new TableView<>();
    private final ComboBox<Instructor> assignInstructor = new ComboBox<>();
    private final ComboBox<Course> assignCourse = new ComboBox<>();
    private final ComboBox<Instructor> infoInstructor = new ComboBox<>();
    private final ComboBox<Course> infoCourse = new ComboBox<>();
    private final TextArea instructorInfo = new TextArea();
    private final TextArea courseInfo = new TextArea();
    private final TableView<Student> studentsTable = new TableView<>();
    private final TextField studentSearch = new TextField();
    private final ComboBox<Course> studentCourse = new ComboBox<>();
    private final TextArea studentInfo = new TextArea();

    public AdminView(GradingSystem system, Stage stage, Adminstrator administrator) {
        this.system = system;
        this.stage = stage;
        this.administrator = administrator;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(tab("Courses", buildCourses()),
                tab("Instructors", buildInstructors()), tab("Students", buildStudents()),
                tab("Information", buildInformation()));
        root.setCenter(tabs);
        refresh();
        stage.setTitle("Administrator Dashboard - " + administrator.getName());
        stage.setScene(new Scene(root, 900, 600));
        stage.show();
    }

    private HBox buildHeader() {
        Label title = new Label("Administrator Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label identity = new Label("Welcome, " + administrator.getName() + "  |  ID: " + administrator.getId());
        VBox heading = new VBox(4, title, identity);
        Button logout = new Button("Logout");
        logout.setOnAction(e -> onLogout());
        HBox header = new HBox(15, heading, logout);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(heading, Priority.ALWAYS);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #dddddd; -fx-border-width: 0 0 1 0;");
        return header;
    }

    private VBox buildCourses() {
        coursesTable.setPlaceholder(new Label("No courses available."));
        coursesTable.getColumns().addAll(java.util.Arrays.asList(
                column("Code", Course::getCourseCode, 0.16),
                column("Title", Course::getCourseTitle, 0.38),
                column("Credit Hours", c -> String.valueOf(c.getCreditHours()), 0.16),
                column("Instructor", Course::getInstructorName, 0.30)));
        Button add = new Button("Add Course");
        Button delete = new Button("Delete Course");
        add.setOnAction(e -> onAddCourse());
        delete.setOnAction(e -> onDeleteCourse());
        VBox pane = new VBox(12, new Label("Courses"), coursesTable, new HBox(10, add, delete));
        pane.setPadding(new Insets(16));
        VBox.setVgrow(coursesTable, Priority.ALWAYS);
        return pane;
    }

    private TableColumn<Course, String> column(String title, Function<Course, String> getter, double share) {
        TableColumn<Course, String> column = new TableColumn<>(title);
        column.prefWidthProperty().bind(coursesTable.widthProperty().multiply(share));
        column.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        return column;
    }

    private VBox buildInstructors() {
        configureInstructorChoice(assignInstructor);
        configureInstructorChoice(infoInstructor);
        configureCourseChoice(assignCourse);
        Button assign = new Button("Assign Instructor");
        assign.setOnAction(e -> onAssign());
        Button view = new Button("View Instructor Info");
        view.setOnAction(e -> onInstructorInfo());
        Button add = new Button("Add Instructor");
        add.setOnAction(e -> onAddInstructor());
        Button remove = new Button("Remove from Course");
        remove.setOnAction(e -> onRemoveInstructor());
        instructorInfo.setEditable(false);
        instructorInfo.setWrapText(true);
        VBox pane = new VBox(12, new HBox(10, add), new Label("Select an instructor and course"),
                new HBox(10, assignInstructor, assignCourse, assign, remove),
                new Label("Instructor information"),
                new HBox(10, infoInstructor, view), instructorInfo);
        pane.setPadding(new Insets(16));
        VBox.setVgrow(instructorInfo, Priority.ALWAYS);
        return pane;
    }

    private VBox buildStudents() {
        studentSearch.setPromptText("Search by name, email or ID");
        studentSearch.textProperty().addListener((observable, oldValue, newValue) -> refreshStudents());
        studentsTable.setPlaceholder(new Label("No matching students."));
        studentsTable.getColumns().addAll(java.util.Arrays.asList(
                studentColumn("Name", Student::getName),
                studentColumn("Email", Student::getEmail),
                studentColumn("ID", s -> s.getId().toString()),
                studentColumn("GPA", s -> String.format(Locale.ROOT, "%.2f", s.getGPA()))));
        studentsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> studentInfo.clear());
        configureCourseChoice(studentCourse);
        Button add = new Button("Add Student");
        add.setOnAction(e -> onAddStudent());
        Button remove = new Button("Remove from Course");
        remove.setOnAction(e -> onRemoveStudent());
        Button view = new Button("View Student Info");
        view.setOnAction(e -> onStudentInfo());
        Button assign = new Button("Assign to Course");
        assign.setOnAction(e -> onAssignStudent());
        studentInfo.setEditable(false);
        studentInfo.setWrapText(true);
        VBox pane = new VBox(10, studentSearch, studentsTable, new HBox(10, add, view),
                new Label("Select a course for the selected student"),
                new HBox(10, studentCourse, assign, remove), studentInfo);
        pane.setPadding(new Insets(16));
        VBox.setVgrow(studentsTable, Priority.ALWAYS);
        studentInfo.setPrefRowCount(6);
        return pane;
    }

    private TableColumn<Student, String> studentColumn(String title, Function<Student, String> getter) {
        TableColumn<Student, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        column.setPrefWidth(title.equals("ID") ? 255 : 165);
        return column;
    }

    private VBox buildInformation() {
        configureCourseChoice(infoCourse);
        Button view = new Button("View Course Info");
        view.setOnAction(e -> onCourseInfo());
        courseInfo.setEditable(false);
        courseInfo.setWrapText(true);
        VBox pane = new VBox(12, new Label("Course information"),
                new HBox(10, infoCourse, view), courseInfo);
        pane.setPadding(new Insets(16));
        VBox.setVgrow(courseInfo, Priority.ALWAYS);
        return pane;
    }

    private void configureInstructorChoice(ComboBox<Instructor> choice) {
        configureChoice(choice, "Select an instructor", Instructor::getName);
    }

    private void configureCourseChoice(ComboBox<Course> choice) {
        configureChoice(choice, "Select a course",
                c -> c.getCourseCode() + " - " + c.getCourseTitle());
    }

    private <T> void configureChoice(ComboBox<T> choice, String prompt, Function<T, String> display) {
        choice.setPromptText(prompt);
        choice.setCellFactory(list -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : display.apply(item));
            }
        });
        choice.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : display.apply(item));
            }
        });
    }

    private Tab tab(String title, javafx.scene.Node content) {
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private void onAddCourse() {
        try {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.initOwner(stage);
            dialog.setTitle("Add Course");
            TextField code = new TextField();
            TextField title = new TextField();
            TextField credits = new TextField();
            GridPane form = new GridPane();
            form.setHgap(10);
            form.setVgap(10);
            form.setPadding(new Insets(12));
            form.addRow(0, new Label("Course code"), code);
            form.addRow(1, new Label("Course title"), title);
            form.addRow(2, new Label("Credit hours"), credits);
            dialog.getDialogPane().setContent(form);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(
                    javafx.event.ActionEvent.ACTION, event -> {
                        if (code.getText().trim().isEmpty() || title.getText().trim().isEmpty()
                                || credits.getText().trim().isEmpty()) {
                            event.consume();
                            AlertHelper.showError("Enter a course code, title and credit hours.");
                            return;
                        }
                        try {
                            Integer.parseInt(credits.getText().trim());
                        } catch (NumberFormatException e) {
                            event.consume();
                            AlertHelper.showError("Credit hours must be a whole number.");
                        }
                    });
            Optional<ButtonType> result = dialog.showAndWait();
            if (!result.isPresent() || result.get() != ButtonType.OK) {
                return;
            }
            Course course = new Course(code.getText().trim(), title.getText().trim(),
                    null, Integer.parseInt(credits.getText().trim()));
            system.getCourseUseCase().addCourse(course);
            refresh();
            AlertHelper.showInfo("Course added.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onDeleteCourse() {
        try {
            Course course = coursesTable.getSelectionModel().getSelectedItem();
            if (course == null) {
                AlertHelper.showError("Select a course to delete.");
                return;
            }
            if (!AlertHelper.confirm("Delete " + course.getCourseTitle() + "?")) {
                return;
            }
            administrator.deleteCourse(course);
            system.getCourseUseCase().removeCourse(course);
            refresh();
            AlertHelper.showInfo("Course deleted.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onAssign() {
        try {
            Instructor instructor = assignInstructor.getValue();
            Course course = assignCourse.getValue();
            if (instructor == null || course == null) {
                AlertHelper.showError("Select an instructor and a course.");
                return;
            }
            administrator.setInstructor(instructor, course);
            refresh();
            AlertHelper.showInfo("Instructor assigned.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onInstructorInfo() {
        try {
            Instructor instructor = infoInstructor.getValue();
            if (instructor == null) {
                AlertHelper.showError("Select an instructor first.");
                return;
            }
            instructorInfo.setText(String.join(System.lineSeparator(),
                    administrator.getInstructorInfo(instructor)));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private Optional<String[]> personForm(String title, String... labels) {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle(title);
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(12));
        TextField[] fields = new TextField[labels.length];
        ComboBox<AcademicTitle> academicTitle = new ComboBox<>(
                FXCollections.observableArrayList(AcademicTitle.values()));
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals("Academic title")) {
                form.addRow(i, new Label(labels[i]), academicTitle);
            } else {
                fields[i] = labels[i].equals("Password") ? new PasswordField() : new TextField();
                form.addRow(i, new Label(labels[i]), fields[i]);
            }
        }
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    for (int i = 0; i < labels.length; i++) {
                        if ((fields[i] == null && academicTitle.getValue() == null)
                                || (fields[i] != null && fields[i].getText().trim().isEmpty())) {
                            event.consume();
                            AlertHelper.showError("Please complete " + labels[i] + ".");
                            return;
                        }
                        if (labels[i].equals("Graduation year")) {
                            try {
                                Integer.parseInt(fields[i].getText().trim());
                            } catch (NumberFormatException e) {
                                event.consume();
                                AlertHelper.showError("Graduation year must be a whole number.");
                                return;
                            }
                        }
                    }
                });
        dialog.setResultConverter(type -> {
            if (type != ButtonType.OK) return null;
            String[] values = new String[labels.length];
            for (int i = 0; i < labels.length; i++) {
                values[i] = fields[i] == null ? academicTitle.getValue().name()
                        : labels[i].equals("Password") ? fields[i].getText() : fields[i].getText().trim();
            }
            return values;
        });
        return dialog.showAndWait();
    }

    private void onAddInstructor() {
        try {
            Optional<String[]> result = personForm("Add Instructor", "Name", "Email", "Phone",
                    "Password", "Academic title", "Department");
            if (!result.isPresent()) return;
            String[] v = result.get();
            system.getInstructorUseCase().addInstructor(
                    new Instructor(v[0], v[1], v[2], v[3], AcademicTitle.valueOf(v[4]), v[5]));
            refresh();
            AlertHelper.showInfo("Instructor added.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onRemoveInstructor() {
        try {
            Instructor instructor = assignInstructor.getValue();
            Course course = assignCourse.getValue();
            if (instructor == null || course == null) {
                AlertHelper.showError("Select an instructor and a course.");
                return;
            }
            if (!AlertHelper.confirm("Remove " + instructor.getName()
                    + " from " + course.getCourseTitle() + "?")) return;
            administrator.unassignInstructor(instructor, course);
            refresh();
            AlertHelper.showInfo("Instructor removed from the course.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onAddStudent() {
        try {
            Optional<String[]> result = personForm("Add Student", "Name", "Email", "Phone",
                    "Password", "Graduation year");
            if (!result.isPresent()) return;
            String[] v = result.get();
            Student student = new Student(v[0], v[1], v[2], v[3], Integer.parseInt(v[4]));
            system.getStudentUseCase().addStudent(student);
            studentSearch.clear();
            refresh();
            studentsTable.getSelectionModel().select(student);
            AlertHelper.showInfo("Student added.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onRemoveStudent() {
        try {
            Student student = studentsTable.getSelectionModel().getSelectedItem();
            Course course = studentCourse.getValue();
            if (student == null || course == null) {
                AlertHelper.showError("Select a student and a course.");
                return;
            }
            if (!AlertHelper.confirm("Remove " + student.getName()
                    + " from " + course.getCourseTitle() + "?")) return;
            student.removeCourseByAdministrator(course);
            refresh();
            studentsTable.getSelectionModel().select(student);
            AlertHelper.showInfo("Student removed from the course.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onStudentInfo() {
        try {
            Student student = studentsTable.getSelectionModel().getSelectedItem();
            if (student == null) {
                AlertHelper.showError("Select a student first.");
                return;
            }
            studentInfo.setText("Email: " + student.getEmail() + "\nPhone: " + student.getPhone()
                    + "\nGraduation year: " + student.getGradYear()
                    + String.format(Locale.ROOT, "\nGPA: %.2f\n", student.getGPA())
                    + system.getStatisticsUseCase().getStudentTranscript(student));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onAssignStudent() {
        try {
            Student student = studentsTable.getSelectionModel().getSelectedItem();
            Course course = studentCourse.getValue();
            if (student == null || course == null) {
                AlertHelper.showError("Select a student and a course.");
                return;
            }
            student.takeCourse(course);
            refresh();
            studentsTable.getSelectionModel().select(student);
            AlertHelper.showInfo("Student assigned to course.");
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onCourseInfo() {
        try {
            Course course = infoCourse.getValue();
            if (course == null) {
                AlertHelper.showError("Select a course first.");
                return;
            }
            courseInfo.setText(String.join(System.lineSeparator(), administrator.getCourseInfo(course)));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onLogout() {
        try {
            if (AlertHelper.confirm("Log out?")) {
                new LoginView(system, stage).show();
                stage.setTitle("Student Grading System");
            }
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void refresh() {
        coursesTable.setItems(FXCollections.observableArrayList(system.getCourses()));
        coursesTable.refresh();
        assignCourse.setItems(FXCollections.observableArrayList(system.getCourses()));
        infoCourse.setItems(FXCollections.observableArrayList(system.getCourses()));
        assignInstructor.setItems(FXCollections.observableArrayList(system.getInstructors()));
        infoInstructor.setItems(FXCollections.observableArrayList(system.getInstructors()));
        assignCourse.getSelectionModel().clearSelection();
        infoCourse.getSelectionModel().clearSelection();
        assignInstructor.getSelectionModel().clearSelection();
        infoInstructor.getSelectionModel().clearSelection();
        studentCourse.setItems(FXCollections.observableArrayList(system.getCourses()));
        studentCourse.getSelectionModel().clearSelection();
        refreshStudents();
        studentInfo.clear();
        instructorInfo.clear();
        courseInfo.clear();
    }

    private void refreshStudents() {
        Student selected = studentsTable.getSelectionModel().getSelectedItem();
        String query = studentSearch.getText().trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student student : system.getStudents()) {
            if (student.getName().toLowerCase(Locale.ROOT).contains(query)
                    || student.getEmail().toLowerCase(Locale.ROOT).contains(query)
                    || student.getId().toString().toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(student);
            }
        }
        studentsTable.setItems(FXCollections.observableArrayList(matches));
        if (selected != null && matches.contains(selected)) {
            studentsTable.getSelectionModel().select(selected);
        }
    }
}