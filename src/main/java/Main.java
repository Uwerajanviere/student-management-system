import controller.StudentController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Main entry point and primary View of the Student Management System.
 *
 * Layout (BorderPane):
 *   TOP    — Application title
 *   CENTER — Search bar + TableView
 *   RIGHT  — Input form (add / update)
 *   BOTTOM — Action buttons (Add, Update, Delete, Clear)
 *
 * Communicates exclusively through StudentController — no SQL here.
 */
public class Main extends Application {

    // ─── Controller ───────────────────────────────────────────────────────────
    private final StudentController controller = new StudentController();

    // ─── UI Controls (form fields) ────────────────────────────────────────────
    private TextField tfFirstName;
    private TextField tfLastName;
    private TextField tfEmail;
    private TextField tfDepartment;
    private TextField tfAge;
    private TextField tfSearch;

    // ─── Table ────────────────────────────────────────────────────────────────
    private TableView<Student> tableView;
    private ObservableList<Student> studentList;

    // ─── State: tracks which student is selected for update/delete ───────────
    private int selectedStudentId = -1;

    // ─── Application Entry Point ──────────────────────────────────────────────

    public static void main(String[] args) {
        launch(args);
    }

    // ─── JavaFX Lifecycle ─────────────────────────────────────────────────────

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Student Management System");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        root.setTop(buildTopSection());
        root.setCenter(buildCenterSection());
        root.setRight(buildRightSection());
        root.setBottom(buildBottomSection());

        Scene scene = new Scene(root, 1000, 650);

        // Load external CSS stylesheet
        String css = getClass().getResource("/application.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(580);
        primaryStage.show();

        // Load data when the app starts
        loadAllStudents();
    }

    /**
     * Called when the application window is closed.
     * Closes the database connection gracefully.
     */
    @Override
    public void stop() {
        database.DatabaseConnection.closeConnection();
    }

    // ─── Section Builders ─────────────────────────────────────────────────────

    /**
     * TOP — Application title label.
     */
    private VBox buildTopSection() {
        Label title = new Label("Student Management System");
        title.getStyleClass().add("title-label");

        VBox top = new VBox(title);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(18, 10, 18, 10));
        top.getStyleClass().add("top-section");
        return top;
    }

    /**
     * CENTER — Search bar above the TableView.
     */
    private VBox buildCenterSection() {
        // Search bar
        tfSearch = new TextField();
        tfSearch.setPromptText("Search by First Name, Last Name or Department...");
        tfSearch.getStyleClass().add("search-field");

        // Trigger search on every keystroke
        tfSearch.textProperty().addListener((obs, oldVal, newVal) -> handleSearch(newVal));

        HBox searchBar = new HBox(new Label("Search:"), tfSearch);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setSpacing(8);
        searchBar.setPadding(new Insets(0, 0, 8, 0));
        HBox.setHgrow(tfSearch, Priority.ALWAYS);

        // Table
        tableView = buildTableView();
        VBox.setVgrow(tableView, Priority.ALWAYS);

        VBox center = new VBox(10, searchBar, tableView);
        center.setPadding(new Insets(10, 10, 10, 15));
        return center;
    }

    /**
     * RIGHT — Input form with labels and text fields.
     */
    private VBox buildRightSection() {
        Label formTitle = new Label("Student Details");
        formTitle.getStyleClass().add("form-title");

        tfFirstName  = new TextField();
        tfLastName   = new TextField();
        tfEmail      = new TextField();
        tfDepartment = new TextField();
        tfAge        = new TextField();

        tfFirstName .setPromptText("e.g. John");
        tfLastName  .setPromptText("e.g. Doe");
        tfEmail     .setPromptText("e.g. john@email.com");
        tfDepartment.setPromptText("e.g. Computer Science");
        tfAge       .setPromptText("e.g. 20");

        VBox form = new VBox(10,
                formTitle,
                formRow("First Name:",  tfFirstName),
                formRow("Last Name:",   tfLastName),
                formRow("Email:",       tfEmail),
                formRow("Department:",  tfDepartment),
                formRow("Age:",         tfAge)
        );
        form.setPadding(new Insets(15, 15, 15, 10));
        form.setPrefWidth(260);
        form.getStyleClass().add("form-panel");
        return form;
    }

    /**
     * BOTTOM — Action buttons: Add, Update, Delete, Clear.
     */
    private HBox buildBottomSection() {
        Button btnAdd    = new Button("Add");
        Button btnUpdate = new Button("Update");
        Button btnDelete = new Button("Delete");
        Button btnClear  = new Button("Clear");

        btnAdd   .getStyleClass().addAll("btn", "btn-add");
        btnUpdate.getStyleClass().addAll("btn", "btn-update");
        btnDelete.getStyleClass().addAll("btn", "btn-delete");
        btnClear .getStyleClass().addAll("btn", "btn-clear");

        btnAdd   .setPrefWidth(100);
        btnUpdate.setPrefWidth(100);
        btnDelete.setPrefWidth(100);
        btnClear .setPrefWidth(100);

        btnAdd   .setOnAction(e -> handleAdd());
        btnUpdate.setOnAction(e -> handleUpdate());
        btnDelete.setOnAction(e -> handleDelete());
        btnClear .setOnAction(e -> handleClear());

        HBox bottom = new HBox(12, btnAdd, btnUpdate, btnDelete, btnClear);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(12, 10, 15, 10));
        bottom.getStyleClass().add("bottom-section");
        return bottom;
    }

    // ─── TableView Builder ────────────────────────────────────────────────────

    /**
     * Creates and configures the TableView with all required columns.
     */
    @SuppressWarnings("unchecked")
    private TableView<Student> buildTableView() {
        studentList = FXCollections.observableArrayList();
        TableView<Student> table = new TableView<>(studentList);
        table.setPlaceholder(new Label("No students found."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ID column
        TableColumn<Student, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(60);
        colId.setMinWidth(40);

        // First Name column
        TableColumn<Student, String> colFirst = new TableColumn<>("First Name");
        colFirst.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        // Last Name column
        TableColumn<Student, String> colLast = new TableColumn<>("Last Name");
        colLast.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        // Email column
        TableColumn<Student, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Department column
        TableColumn<Student, String> colDept = new TableColumn<>("Department");
        colDept.setCellValueFactory(new PropertyValueFactory<>("department"));

        // Age column
        TableColumn<Student, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colAge.setMaxWidth(60);
        colAge.setMinWidth(40);

        table.getColumns().addAll(colId, colFirst, colLast, colEmail, colDept, colAge);

        // When a row is selected, populate the form for editing
        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        populateForm(newSelection);
                    }
                });

        return table;
    }

    // ─── Event Handlers ───────────────────────────────────────────────────────

    /**
     * Handles the Add button click.
     * Reads form fields, delegates to controller, then refreshes the table.
     */
    private void handleAdd() {
        try {
            controller.addStudent(
                    tfFirstName.getText(),
                    tfLastName.getText(),
                    tfEmail.getText(),
                    tfDepartment.getText(),
                    tfAge.getText()
            );
            showInfo("Success", "Student added successfully.");
            handleClear();
            loadAllStudents();

        } catch (IllegalArgumentException e) {
            showError("Validation Error", e.getMessage());
        } catch (SQLException e) {
            showError("Database Error", "Failed to add student:\n" + e.getMessage());
        }
    }

    /**
     * Handles the Update button click.
     * Requires a student to be selected (selectedStudentId must be set).
     */
    private void handleUpdate() {
        try {
            controller.updateStudent(
                    selectedStudentId,
                    tfFirstName.getText(),
                    tfLastName.getText(),
                    tfEmail.getText(),
                    tfDepartment.getText(),
                    tfAge.getText()
            );
            showInfo("Success", "Student updated successfully.");
            handleClear();
            loadAllStudents();

        } catch (IllegalArgumentException e) {
            showError("Validation Error", e.getMessage());
        } catch (SQLException e) {
            showError("Database Error", "Failed to update student:\n" + e.getMessage());
        }
    }

    /**
     * Handles the Delete button click.
     * Shows a confirmation dialog before deleting.
     */
    private void handleDelete() {
        if (selectedStudentId <= 0) {
            showError("No Selection", "Please select a student from the table to delete.");
            return;
        }

        // Ask for confirmation
        Optional<ButtonType> result = showConfirmation(
                "Confirm Delete",
                "Are you sure you want to delete this student?\nThis action cannot be undone."
        );

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                controller.deleteStudent(selectedStudentId);
                showInfo("Deleted", "Student deleted successfully.");
                handleClear();
                loadAllStudents();

            } catch (IllegalArgumentException e) {
                showError("Validation Error", e.getMessage());
            } catch (SQLException e) {
                showError("Database Error", "Failed to delete student:\n" + e.getMessage());
            }
        }
    }

    /**
     * Handles the Clear button click.
     * Resets the form and clears the table selection.
     */
    private void handleClear() {
        tfFirstName .clear();
        tfLastName  .clear();
        tfEmail     .clear();
        tfDepartment.clear();
        tfAge       .clear();
        selectedStudentId = -1;
        tableView.getSelectionModel().clearSelection();
    }

    /**
     * Handles live search as the user types in the search field.
     * If the field is empty, reloads all students.
     *
     * @param keyword the current text in the search field
     */
    private void handleSearch(String keyword) {
        try {
            List<Student> results;
            if (keyword == null || keyword.trim().isEmpty()) {
                results = controller.getAllStudents();
            } else {
                results = controller.searchStudents(keyword);
            }
            studentList.setAll(results);
        } catch (SQLException e) {
            showError("Search Error", "Failed to search students:\n" + e.getMessage());
        }
    }

    // ─── Helper Methods ───────────────────────────────────────────────────────

    /**
     * Loads all students from the database and populates the table.
     */
    private void loadAllStudents() {
        try {
            List<Student> students = controller.getAllStudents();
            studentList.setAll(students);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load students:\n" + e.getMessage());
        }
    }

    /**
     * Populates the input form with data from the selected student.
     * Also sets selectedStudentId so update/delete know which record to act on.
     *
     * @param student the selected Student
     */
    private void populateForm(Student student) {
        selectedStudentId = student.getId();
        tfFirstName .setText(student.getFirstName());
        tfLastName  .setText(student.getLastName());
        tfEmail     .setText(student.getEmail());
        tfDepartment.setText(student.getDepartment());
        tfAge       .setText(String.valueOf(student.getAge()));
    }

    /**
     * Creates a label + text field row for the form panel.
     *
     * @param labelText the label shown above the field
     * @param field     the TextField
     * @return a VBox containing the label and field
     */
    private VBox formRow(String labelText, TextField field) {
        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");
        field.getStyleClass().add("form-field");
        field.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, label, field);
    }

    // ─── Alert Dialogs ────────────────────────────────────────────────────────

    /**
     * Shows an information alert dialog.
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows an error alert dialog.
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Shows a confirmation dialog with OK and Cancel buttons.
     *
     * @return the Optional ButtonType the user clicked
     */
    private Optional<ButtonType> showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait();
    }
}
