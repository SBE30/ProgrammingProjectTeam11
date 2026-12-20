package ui;

import entities.Assessment;
import entities.Course;
import entities.Enrollment;
import entities.Instructor;
import entities.Student;
import enums.AssessmentType;
import enums.Grade;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import system.GradingSystem;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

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
    private SplitPane dashboard;
    private final TabPane compactDashboard = new TabPane();
    private VBox coursesPanel;
    private VBox centerPanel;
    private VBox statsPanel;
    private boolean compactLayout;

    private static final double COMPACT_LAYOUT_WIDTH = 900;

    public InstructorView(GradingSystem system, Stage stage, Instructor instructor) {
        this.system = system;
        this.stage = stage;
        this.instructor = instructor;
    }

    public void show() {
        BorderPane root = new BorderPane();
        root.setTop(buildHeader());

        coursesPanel = buildCoursesPanel();
        centerPanel = buildCenterPanel();
        statsPanel = buildStatsPanel();
        dashboard = new SplitPane(coursesPanel, centerPanel, statsPanel);
        dashboard.setDividerPositions(0.23, 0.72);
        root.setCenter(dashboard);

        // preselect the first course so every panel starts populated
        if (!coursesList.getItems().isEmpty()) {
            coursesList.getSelectionModel().selectFirst();
        }

        stage.setScene(new Scene(root));
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        root.widthProperty().addListener((obs, oldWidth, newWidth) ->
                updateResponsiveLayout(root, newWidth.doubleValue()));
        updateResponsiveLayout(root, root.getWidth());
    }

    // ---------- layout builders ----------

    private void updateResponsiveLayout(BorderPane root, double width) {
        boolean useCompactLayout = width < COMPACT_LAYOUT_WIDTH;
        if (useCompactLayout == compactLayout) {
            return;
        }

        if (useCompactLayout) {
            dashboard.getItems().clear();
            compactDashboard.getTabs().setAll(
                    createTab("Students", centerPanel),
                    createTab("My Courses", coursesPanel),
                    createTab("Statistics", statsPanel));
            root.setCenter(compactDashboard);
        } else {
            compactDashboard.getTabs().clear();
            dashboard.getItems().setAll(coursesPanel, centerPanel, statsPanel);
            root.setCenter(dashboard);
        }

        compactLayout = useCompactLayout;
    }

    private Tab createTab(String title, VBox content) {
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private VBox buildHeader() {
        Label title = new Label("Instructor Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label info = new Label(instructor.getName() + "  |  " + instructor.getTitle()
                + "  |  " + instructor.getDept() + "  |  " + instructor.getEmail());
        info.setWrapText(true);
        info.setMaxWidth(Double.MAX_VALUE);

        VBox header = new VBox(4, title, info);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setStyle("-fx-background-color: #f4f4f4; -fx-border-color: #dddddd; -fx-border-width: 0 0 1 0;");
        return header;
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
        studentsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldStudent, newStudent) -> loadGradeFields());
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
        TableColumn<Student, String> gradeCol = new TableColumn<>("Final grade");
        gradeCol.setCellValueFactory(data -> {
            Course course = coursesList.getSelectionModel().getSelectedItem();
            Grade grade = course == null ? null : data.getValue().getGrade(course);
            Enrollment enrollment = course == null ? null : data.getValue().getEnrollmentByCourse(course);
            String result = grade == null ? "—" : grade.toString();
            return new SimpleStringProperty(result);
        });

        nameCol.setComparator(String.CASE_INSENSITIVE_ORDER);
        studentsTable.getColumns().setAll(List.of(idCol, nameCol, emailCol, gradYearCol, gradeCol));
        studentsTable.getSortOrder().setAll(List.of(nameCol));
        studentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        studentsTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        studentsTable.setPlaceholder(new Label("Select a course to view its students."));
    }

    private VBox buildGradingPanel() {
        Label title = new Label("Assessments and Grades");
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

        assessmentCombo.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldValue, newValue) -> loadGradeFields());
        gradeCombo.setPromptText("Select grade");
        gradeCombo.getItems().setAll(Grade.values());

        Button setGradeButton = new Button("Save Grade");
        setGradeButton.setOnAction(e -> handleSetGrade());

        FlowPane controls = new FlowPane(10, 10, assessmentCombo, gradeCombo, setGradeButton);
        controls.setAlignment(Pos.CENTER_LEFT);

        Button createButton = new Button("Create Assessment");
        createButton.setOnAction(e -> handleCreateAssessment());

        Button removeButton = new Button("Remove Assessment");
        removeButton.setOnAction(e -> handleRemoveAssessment());
        FlowPane assessmentActions = new FlowPane(10, 10, createButton, removeButton);

        VBox box = new VBox(8, title, controls, assessmentActions);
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
        VBox.setVgrow(histogram, Priority.ALWAYS);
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
        histogram.setMinHeight(160);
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
        loadGradeFields();

        statsArea.clear();
        updateHistogram(course);
    }

    private void loadGradeFields() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        Student student = studentsTable.getSelectionModel().getSelectedItem();
        Assessment assessment = assessmentCombo.getValue();
        Enrollment enrollment = course == null || student == null ? null : student.getEnrollmentByCourse(course);
        Grade grade = enrollment == null || assessment == null ? null : enrollment.getAssessmentGrade(assessment);
        gradeCombo.setValue(grade);
    }

    private void handleCreateAssessment() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        if (course == null) {
            showError("Select one of your courses first.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Create Assessment");
        dialog.setHeaderText(course.getCourseCode() + " — " + course.getCourseTitle());
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField titleField = new TextField();
        titleField.setPromptText("Assessment name");
        ComboBox<AssessmentType> typeField = new ComboBox<>();
        typeField.getItems().setAll(AssessmentType.values());
        typeField.getSelectionModel().selectFirst();
        TextField weightField = new TextField();
        weightField.setPromptText("e.g. 20");
        DatePicker deadlineField = new DatePicker(LocalDate.now().plusDays(14));
        Label error = new Label();
        error.setWrapText(true);
        error.setStyle("-fx-text-fill: #b00020;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(15));
        form.add(new Label("Name"), 0, 0);
        form.add(titleField, 1, 0);
        form.add(new Label("Type"), 0, 1);
        form.add(typeField, 1, 1);
        form.add(new Label("Weight"), 0, 2);
        form.add(weightField, 1, 2);
        form.add(new Label("Deadline"), 0, 3);
        form.add(deadlineField, 1, 3);
        form.add(new Label("Weights are relative to the course total."), 0, 4, 2, 1);
        form.add(error, 0, 5, 2, 1);
        dialog.getDialogPane().setContent(form);

        // Keep the form open when the entered values are invalid.
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(
                ActionEvent.ACTION, event -> {
                    try {
                        double weight = Double.parseDouble(weightField.getText().trim());
                        system.getGradingUseCase().createAssessment(instructor, course,
                                titleField.getText(), typeField.getValue(), weight, deadlineField.getValue());
                    } catch (NumberFormatException ex) {
                        error.setText("Enter a numeric weight.");
                        event.consume();
                    } catch (IllegalArgumentException ex) {
                        error.setText(ex.getMessage());
                        event.consume();
                    }
                });
        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        assessmentCombo.getItems().setAll(course.getAllAssessments());
        assessmentCombo.getSelectionModel().selectLast();
        studentsTable.refresh();
        updateHistogram(course);
        if (!statsArea.getText().isEmpty()) {
            handleViewStatistics();
        }
        try {
            system.save();
            showInfo("Assessment created.");
        } catch (IOException ex) {
            showError("Assessment created in memory but could not be saved: " + ex.getMessage());
        }
    }

    private void handleRemoveAssessment() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        Assessment assessment = assessmentCombo.getValue();
        if (course == null || assessment == null) {
            showError("Select a course and assessment first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove " + assessment.getTitle() + " and all its student grades?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmation.setTitle("Remove Assessment");
        confirmation.setHeaderText("This cannot be undone.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            system.getGradingUseCase().removeAssessment(instructor, course, assessment);
            assessmentCombo.getItems().setAll(course.getAllAssessments());
            assessmentCombo.getSelectionModel().clearSelection();
            loadGradeFields();
            studentsTable.refresh();
            updateHistogram(course);
            if (!statsArea.getText().isEmpty()) {
                handleViewStatistics();
            }
            system.save();
            showInfo("Assessment removed.");
        } catch (IOException ex) {
            showError("Assessment removed in memory but could not be saved: " + ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Could not remove assessment: " + ex.getMessage());
        }
    }

    private void handleSetGrade() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        Student student = studentsTable.getSelectionModel().getSelectedItem();
        Assessment assessment = assessmentCombo.getValue();
        Grade grade = gradeCombo.getValue();
        if (course == null || student == null || assessment == null || grade == null) {
            showError("Select a course, student, assessment, and grade first.");
            return;
        }
        Enrollment enrollment = student.getEnrollmentByCourse(course);
        if (enrollment == null) {
            showError("The student is not enrolled in this course.");
            return;
        }
        try {
            system.getGradingUseCase().recordGrade(enrollment, assessment, grade);
            studentsTable.refresh();
            studentsTable.sort();
            updateHistogram(course);
            if (!statsArea.getText().isEmpty()) {
                handleViewStatistics();
            }
            system.save();
            showInfo("Grade saved for " + student.getName() + ". Final grade: " + enrollment.getGrade());
        } catch (IOException ex) {
            showError("Grade updated in memory but could not be saved: " + ex.getMessage());
        } catch (RuntimeException ex) {
            showError("Could not save grade: " + ex.getMessage());
        }
    }

    private void handleViewStatistics() {
        Course course = coursesList.getSelectionModel().getSelectedItem();
        if (course == null) {
            showError("Please select a course first.");
            return;
        }
        try {
            statsArea.setText(system.getCourseUseCase().getCourseStatistics(course.getCourseCode())
                    + system.getCourseUseCase().getGradeHistogram(course));
        } catch (RuntimeException ex) {     // e.g. CourseNotFoundException
            statsArea.clear();
            showError("Could not load statistics: " + ex.getMessage());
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
            series.getData().add(new XYChart.Data<>(g.toString(), count));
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
