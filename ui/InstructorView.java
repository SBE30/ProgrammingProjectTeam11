package ui;

import enums.AssessmentType;
import java.time.LocalDate;
import java.util.Optional;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import entities.Assessment;
import entities.Course;
import entities.Enrollment;
import entities.Instructor;
import entities.Student;
import enums.Grade;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import system.GradingSystem;

/**
 * Dashboard for the logged-in instructor: their courses, the students of the
 * selected course, grade recording, and per-course statistics with a grade
 * histogram. All data comes from the shared GradingSystem and its use cases.
 */
public class InstructorView {
    private final GradingSystem system;
    private final Stage stage;
    private final Instructor instructor;

    private final ListView<Course> coursesList = new ListView<>();
    private final TableView<Student> studentsTable = new TableView<>();
    private final Label studentsTitle = new Label("Enrolled Students");
    private final ComboBox<Assessment> assessmentCombo = new ComboBox<>();
    private final ComboBox<Grade> gradeCombo = new ComboBox<>();
    private final TextArea statsArea = new TextArea();
    private BarChart<String, Number> histogram;

    public InstructorView(GradingSystem system, Stage stage, Instructor instructor) {
        this.system = system;
        this.stage = stage;
        this.instructor = instructor;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setLeft(buildCoursesPanel());
        root.setCenter(buildCenterPanel());
        root.setRight(buildStatsPanel());

        // preselect the first course so every panel starts populated
        if (!coursesList.getItems().isEmpty()) {
            coursesList.getSelectionModel().selectFirst();
        }

        stage.setScene(new Scene(root, 1150, 720));
    }

    // ---------- layout builders ----------

    private HBox buildHeader() {
        Label title = new Label("Instructor Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label info = new Label(instructor.getName() + "  |  " + instructor.getTitle()
                + "  |  " + instructor.getDept() + "  |  " + instructor.getEmail());

        VBox heading = new VBox(4, title, info);
        Button logout = new Button("Logout");
        logout.setOnAction(e -> onLogout());

        HBox header = new HBox(15, heading, logout);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(heading, Priority.ALWAYS);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #dddddd; -fx-border-width: 0 0 1 0;");
        return header;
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

    private VBox buildCoursesPanel() {
        Label title = new Label("My Courses");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        coursesList.setPrefWidth(260);
        coursesList.setPlaceholder(new Label("No courses assigned to you."));
        coursesList.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        coursesList.getItems().setAll(instructor.getCoursesTaughtBy());
        coursesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Course course, boolean empty) {
                super.updateItem(course, empty);
                setText(empty || course == null
                        ? null
                        : course.getCourseCode() + " — " + course.getCourseTitle());
            }
        });
        coursesList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldCourse, newCourse) -> onCourseSelected(newCourse));

        VBox panel = new VBox(10, title, coursesList);
        panel.setPadding(new Insets(15));
        VBox.setVgrow(coursesList, Priority.ALWAYS);
        return panel;
    }

    private VBox buildCenterPanel() {
        studentsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        setupStudentsTable();

        VBox panel = new VBox(10, studentsTitle, studentsTable, buildGradingPanel());
        panel.setPadding(new Insets(15));
        VBox.setVgrow(studentsTable, Priority.ALWAYS);
        return panel;
    }

    private void setupStudentsTable() {
        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getId().toString().substring(0, 8)));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

        TableColumn<Student, String> gradYearCol = new TableColumn<>("Grad Year");
        gradYearCol.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getGradYear())));

        // overall grade of the student's enrollment in the currently selected course
        TableColumn<Student, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(data -> {
            Course course = coursesList.getSelectionModel().getSelectedItem();
            Grade grade = course == null ? null : data.getValue().getGrade(course);
            return new SimpleStringProperty(grade == null ? "—" : grade.name());
        });

        studentsTable.getColumns().setAll(List.of(idCol, nameCol, emailCol, gradYearCol, gradeCol));
        studentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        studentsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        studentsTable.setPlaceholder(new Label("Select a course to view its students."));
    }

    private VBox buildGradingPanel() {
        Label title = new Label("Set Grade");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        assessmentCombo.setPromptText("Select assessment");
        assessmentCombo.setPrefWidth(260);
        assessmentCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Assessment assessment) {
                return assessment == null
                        ? ""
                        : assessment.getTitle() + " (weight " + assessment.getWeight() + ")";
            }

            @Override
            public Assessment fromString(String string) {
                return null;    // combo is not editable
            }
        });

        gradeCombo.setPromptText("Select grade");
        gradeCombo.getItems().setAll(Grade.values());

        Button setGradeButton = new Button("Set Grade");
        setGradeButton.setOnAction(e -> handleSetGrade());

        HBox controls = new HBox(10, assessmentCombo, gradeCombo, setGradeButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        Button addAssessmentButton = new Button("Add Assessment");
        addAssessmentButton.disableProperty().bind(
                coursesList.getSelectionModel().selectedItemProperty().isNull());
        addAssessmentButton.setOnAction(e -> handleAddAssessment());

        VBox box = new VBox(8, title, controls, addAssessmentButton);
        box.setPadding(new Insets(10, 0, 0, 0));
        return box;
    }
    

    private VBox buildStatsPanel() {
        Label statsTitle = new Label("Course Statistics");
        statsTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button viewStatsButton = new Button("View Statistics");
        viewStatsButton.setMaxWidth(Double.MAX_VALUE);
        viewStatsButton.setOnAction(e -> handleViewStatistics());

        statsArea.setEditable(false);
        statsArea.setWrapText(true);
        statsArea.setPrefRowCount(14);

        Label chartTitle = new Label("Grade Distribution");
        chartTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        setupHistogram();

        VBox panel = new VBox(10, statsTitle, viewStatsButton, statsArea, chartTitle, histogram);
        panel.setPadding(new Insets(15));
        panel.setPrefWidth(360);
        VBox.setVgrow(statsArea, Priority.ALWAYS);
        return panel;
    }

    private void setupHistogram() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Grade");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Students");
        yAxis.setMinorTickCount(0);

        histogram = new BarChart<>(xAxis, yAxis);
        histogram.setLegendVisible(false);
        histogram.setAnimated(false);
        histogram.setPrefHeight(240);
        histogram.setMinHeight(200);
    }

    // ---------- behaviour ----------

    private void onCourseSelected(Course course) {
        if (course == null) {
            studentsTitle.setText("Enrolled Students");
            studentsTable.getItems().clear();
            studentsTable.setPlaceholder(new Label("Select a course to view its students."));
            assessmentCombo.getItems().clear();
            statsArea.clear();
            updateHistogram(null);
            return;
        }

        studentsTitle.setText("Enrolled Students — " + course.getCourseCode());
        studentsTable.getItems().setAll(course.getStudentsInCourse());
        studentsTable.setPlaceholder(new Label("No students enrolled in this course."));

        assessmentCombo.getItems().setAll(course.getAllAssessments());
        assessmentCombo.getSelectionModel().clearSelection();
        gradeCombo.getSelectionModel().clearSelection();

        statsArea.clear();
        updateHistogram(course);
    }

    private void handleSetGrade() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        Student student = studentsTable.getSelectionModel().getSelectedItem();
        Assessment assessment = assessmentCombo.getValue();
        Grade grade = gradeCombo.getValue();

        if (course == null) {
            showError("Please select a course first.");
            return;
        }
        if (student == null) {
            showError("Please select a student from the table.");
            return;
        }
        if (assessment == null) {
            showError("Please select an assessment.");
            return;
        }
        if (grade == null) {
            showError("Please select a grade.");
            return;
        }

        Enrollment enrollment = student.getEnrollmentByCourse(course);
        if (enrollment == null) {
            showError(student.getName() + " is not enrolled in "
                    + course.getCourseCode() + ".");
            return;
        }

        try {
            system.getGradingUseCase().recordGrade(enrollment, assessment, grade);
            showInfo("Recorded grade " + grade + " for " + student.getName()
                    + " in \"" + assessment.getTitle() + "\" (" + course.getCourseCode() + ").");

            studentsTable.refresh();        // the Grade column shows the new overall grade
            updateHistogram(course);
            if (!statsArea.getText().isEmpty()) {
                handleViewStatistics();     // keep displayed statistics in sync
            }
        } catch (RuntimeException ex) {     // InvalidMarkException, withdrawn enrollment, ...
            showError("Could not record grade: " + ex.getMessage());
        }
    }

    private void handleViewStatistics() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        if (course == null) {
            showError("Please select a course first.");
            return;
        }
        try {
            statsArea.setText(system.getCourseUseCase().getCourseStatistics(course.getCourseCode()));
        } catch (RuntimeException ex) {     // e.g. CourseNotFoundException
            statsArea.clear();
            showError("Could not load statistics: " + ex.getMessage());
        }
    }
    private void handleAddAssessment() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        if (course == null) {
            showError("Please select a course first.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Add Assessment - " + course.getCourseCode());

        TextField titleField = new TextField();
        TextField weightField = new TextField();
        weightField.setPromptText("e.g. 20");
        DatePicker deadlinePicker = new DatePicker();
        ComboBox<AssessmentType> typeCombo = new ComboBox<>();
        typeCombo.getItems().setAll(AssessmentType.values());
        typeCombo.setPromptText("Select type");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(12));
        form.addRow(0, new Label("Title"), titleField);
        form.addRow(1, new Label("Weight"), weightField);
        form.addRow(2, new Label("Deadline"), deadlinePicker);
        form.addRow(3, new Label("Type"), typeCombo);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // validate the typed input before the dialog closes, so a mistake keeps it open
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {
                    String title = titleField.getText().trim();
                    if (title.isEmpty() || weightField.getText().trim().isEmpty()
                            || typeCombo.getValue() == null) {
                        event.consume();
                        showError("Enter a title, a weight and a type.");
                        return;
                    }
                    try {
                        Double.parseDouble(weightField.getText().trim());
                    } catch (NumberFormatException e) {
                        event.consume();
                        showError("Weight must be a number.");
                        return;
                    }
                    if (course.getAssessment(title) != null) {
                        event.consume();
                        showError("This course already has an assessment called \"" + title + "\".");
                    }
                });

        Optional<ButtonType> result = dialog.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return;
        }

        try {
            LocalDate deadline = deadlinePicker.getValue();          // may be null
            Assessment assessment = new Assessment(titleField.getText().trim(),
                    Double.parseDouble(weightField.getText().trim()), deadline, typeCombo.getValue());
            course.addAssessment(assessment);

            assessmentCombo.getItems().setAll(course.getAllAssessments());
            assessmentCombo.getSelectionModel().select(assessment);
            showInfo("Added \"" + assessment.getTitle() + "\" to " + course.getCourseCode() + ".");
        } catch (RuntimeException ex) {       // e.g. weight not positive
            showError("Could not add assessment: " + ex.getMessage());
        }
    }

    // counts the course's recorded (non-null) grades per grade constant
    private void updateHistogram(Course course) {
        Map<Grade, Integer> counts = new EnumMap<>(Grade.class);
        for (Grade g : Grade.values()) {
            counts.put(g, 0);
        }
        if (course != null) {
            for (Grade g : course.getGrades()) {
                if (g != null) {            // not graded yet: skip, don't count as F
                    counts.merge(g, 1, Integer::sum);
                }
            }
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        int max = 0;
        for (Grade g : Grade.values()) {
            int count = counts.get(g);
            series.getData().add(new XYChart.Data<>(g.name(), count));
            if (count > max) {
                max = count;
            }
        }
        histogram.getData().setAll(List.of(series));

        // integer-only y-axis scaled to the data
        NumberAxis yAxis = (NumberAxis) histogram.getYAxis();
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(Math.max(5, max + 1));
        yAxis.setTickUnit(1);
    }

    // ---------- alerts ----------

    private void showError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }

    private void showInfo(String message) {
        showAlert(Alert.AlertType.INFORMATION, "Information", message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
