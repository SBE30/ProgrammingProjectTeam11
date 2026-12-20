package ui;

import java.util.ArrayList;
import java.util.function.Function;

import entities.Course;
import entities.Student;
import enums.Grade;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import system.GradingSystem;

public class StudentView {

    private static final String NO_GRADE = "-";

    private final GradingSystem system;
    private final Stage stage;
    private final Student student;

    private final TableView<Course> coursesTable = new TableView<>();
    private final ComboBox<Course> courseChoice = new ComboBox<>();
    private final TextArea reportArea = new TextArea();
    private final Label gpaLabel = new Label();

    public StudentView(GradingSystem system, Stage stage, Student student) {
        this.system = system;
        this.stage = stage;
        this.student = student;
    }

    public void show() {
        TabPane tabs = new TabPane(
                tab("My Courses", buildCoursesPane()),
                tab("Grades", buildGradesPane()));
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox root = new VBox(10, buildProfile(), tabs, buildLogoutButton());
        root.setPadding(new Insets(15));

        refresh();
        stage.setTitle("Student Portal - " + student.getName());
        stage.setScene(new Scene(root, 720, 520));
        stage.show();
    }

    // ---------- building the screen ----------

    private HBox buildProfile() {
        Label name = new Label("Name: " + student.getName());
        Label id = new Label("ID: " + student.getId());
        name.setStyle("-fx-font-weight: bold;");
        return new HBox(25, name, id);
    }

    private VBox buildCoursesPane() {
        configureCoursesTable();
        configureCourseChoice();

        Button withdraw = new Button("Withdraw");
        withdraw.disableProperty().bind(
                coursesTable.getSelectionModel().selectedItemProperty().isNull());
        withdraw.setOnAction(e -> onWithdraw());

        Button register = new Button("Register");
        register.disableProperty().bind(courseChoice.valueProperty().isNull());
        register.setOnAction(e -> onRegister());

        HBox registerRow = new HBox(10, courseChoice, register);
        HBox.setHgrow(courseChoice, Priority.ALWAYS);
        VBox.setVgrow(coursesTable, Priority.ALWAYS);

        VBox pane = new VBox(10, coursesTable, withdraw, new Separator(),
                new Label("Register in a new course:"), registerRow);
        pane.setPadding(new Insets(10));
        return pane;
    }

    private void configureCoursesTable() {
        coursesTable.setPlaceholder(new Label("You are not registered in any course."));
        // column widths are shares of the table width (works on every JavaFX version)
        coursesTable.getColumns().add(column("Code", 0.15, Course::getCourseCode));
        coursesTable.getColumns().add(column("Title", 0.35, Course::getCourseTitle));
        coursesTable.getColumns().add(column("Instructor", 0.22, Course::getInstructorName));
        coursesTable.getColumns().add(column("Credit Hours", 0.14,
                c -> Integer.toString(c.getCreditHours())));
        coursesTable.getColumns().add(column("Grade", 0.12, this::gradeText));
    }

    private void configureCourseChoice() {
        courseChoice.setPromptText("Select a course");
        courseChoice.setMaxWidth(Double.MAX_VALUE);
        courseChoice.setConverter(new StringConverter<Course>() {
            @Override
            public String toString(Course course) {
                return course == null ? "" : course.getCourseCode() + " - " + course.getCourseTitle();
            }

            @Override
            public Course fromString(String text) {
                return null;   // the ComboBox is not editable
            }
        });
    }

    private VBox buildGradesPane() {
        reportArea.setEditable(false);
        reportArea.setStyle("-fx-font-family: monospace;");
        gpaLabel.setStyle("-fx-font-weight: bold;");
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        VBox pane = new VBox(10, new Label("Report Card"), reportArea, gpaLabel);
        pane.setPadding(new Insets(10));
        return pane;
    }

    private Button buildLogoutButton() {
        Button logout = new Button("Logout");
        logout.setOnAction(e -> new LoginView(system, stage).show());
        return logout;
    }

    // ---------- actions: read input, call the entity, show the result ----------

    private void onRegister() {
        Course selected = courseChoice.getValue();
        if (selected == null) {
            AlertHelper.showError("Please select a course first.");
            return;
        }
        try {
            student.takeCourse(selected);
            AlertHelper.showInfo("Registered in " + selected.getCourseTitle());
            refresh();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    private void onWithdraw() {
        Course selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Please select a course first.");
            return;
        }
        try {
            if (!AlertHelper.confirm("Withdraw from " + selected.getCourseTitle() + "?")) {
                return;
            }
            student.dropCourse(selected);   // throws if the deadline has passed
            AlertHelper.showInfo("Withdrawn from " + selected.getCourseTitle());
            refresh();
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // ---------- refresh (the getters return copies, so items are re-set) ----------

    private void refresh() {
        try {
            coursesTable.setItems(FXCollections.observableArrayList(activeCourses()));
            courseChoice.setItems(FXCollections.observableArrayList(availableCourses()));
            courseChoice.getSelectionModel().clearSelection();
            reportArea.setText(String.valueOf(student.getReportCard()));
            gpaLabel.setText(String.format("GPA: %.2f", student.getGPA()));
        } catch (RuntimeException e) {
            AlertHelper.showError(e.getMessage());
        }
    }

    // courses the student is currently enrolled in (withdrawn ones are hidden)
    private ArrayList<Course> activeCourses() {
        ArrayList<Course> result = new ArrayList<>();
        for (Course course : student.getCourses()) {
            if (isEnrolled(course)) {
                result.add(course);
            }
        }
        return result;
    }

    // courses the student can still register in
    private ArrayList<Course> availableCourses() {
        ArrayList<Course> result = new ArrayList<>();
        for (Course course : system.getCourses()) {
            if (!isEnrolled(course)) {
                result.add(course);
            }
        }
        return result;
    }

    private boolean isEnrolled(Course course) {
        return course.getEnrollment(student.getId()) != null;   // only active enrollments
    }

    // ---------- small helpers ----------

    // never throws: a missing grade or enrollment just shows "-"
    private String gradeText(Course course) {
        try {
            Grade grade = student.getGrade(course);
            return grade == null ? NO_GRADE : grade.toString();
        } catch (RuntimeException e) {
            return NO_GRADE;
        }
    }

    private TableColumn<Course, String> column(String title, double widthShare,
                                               Function<Course, String> getter) {
        TableColumn<Course, String> column = new TableColumn<>(title);
        column.prefWidthProperty().bind(coursesTable.widthProperty().multiply(widthShare));
        column.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        return column;
    }

    private Tab tab(String title, Node content) {
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }
}

