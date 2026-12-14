import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SchoolManagementApp extends Application {

    private Stage window;

    private ObservableList<Student> studentList =
            FXCollections.observableArrayList();

    private ObservableList<Teacher> teacherList =
            FXCollections.observableArrayList();

    private ObservableList<Grade> gradeList =
            FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        window = stage;
        window.setTitle("School Management System");

        studentList.add(new Student(101, "Youcef", 20));
        studentList.add(new Student(102, "Assil", 21));
        studentList.add(new Student(103, "Aissa", 22));

        teacherList.add(new Teacher(201, "Ahmed", "Mathematics"));
        teacherList.add(new Teacher(202, "Sara", "Physics"));
        teacherList.add(new Teacher(203, "Karim", "Computer Science"));

        gradeList.add(new Grade(301, studentList.get(0), "Mathematics", 15.5));
        gradeList.add(new Grade(302, studentList.get(1), "Physics", 17.0));
        gradeList.add(new Grade(303, studentList.get(2), "Programming", 14.0));

        showLogin();
        window.show();
    }

    private void showLogin() {
        Label title = new Label("School Management System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (username.equals("admin") && password.equals("admin")) {
                showDashboard();
            } else {
                showError("Invalid username or password.");
            }
        });

        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        layout.getChildren().addAll(
                title,
                usernameField,
                passwordField,
                loginButton
        );

        window.setScene(new Scene(layout, 450, 350));
    }

    private void showDashboard() {
        BorderPane root = new BorderPane();

        Label title = new Label("School Management Dashboard");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Button logoutButton = new Button("Logout");
        logoutButton.setOnAction(event -> showLogin());

        HBox topBar = new HBox(20, title, logoutButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15));

        root.setTop(topBar);

        TabPane tabPane = new TabPane();

        Tab studentsTab = new Tab("Students");
        studentsTab.setContent(createStudentView());
        studentsTab.setClosable(false);

        Tab teachersTab = new Tab("Teachers");
        teachersTab.setContent(createTeacherView());
        teachersTab.setClosable(false);

        Tab gradesTab = new Tab("Grades");
        gradesTab.setContent(createGradeView());
        gradesTab.setClosable(false);

        tabPane.getTabs().addAll(
                studentsTab,
                teachersTab,
                gradesTab
        );

        root.setCenter(tabPane);

        window.setScene(new Scene(root, 900, 600));
    }

    private VBox createStudentView() {
        TableView<Student> table = new TableView<>(studentList);

        TableColumn<Student, Integer> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameColumn =
                new TableColumn<>("Name");
        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        TableColumn<Student, Integer> ageColumn =
                new TableColumn<>("Age");
        ageColumn.setCellValueFactory(
                new PropertyValueFactory<>("age"));

        table.getColumns().addAll(idColumn, nameColumn, ageColumn);

        idColumn.setPrefWidth(150);
        nameColumn.setPrefWidth(250);
        ageColumn.setPrefWidth(150);

        TextField idField = new TextField();
        idField.setPromptText("Student ID");

        TextField nameField = new TextField();
        nameField.setPromptText("Student Name");

        TextField ageField = new TextField();
        ageField.setPromptText("Student Age");

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.setOnAction(event -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String name = nameField.getText().trim();
                int age = Integer.parseInt(ageField.getText());

                if (name.isEmpty() || age <= 0) {
                    showError("Enter a valid name and age.");
                    return;
                }

                boolean exists = studentList.stream()
                        .anyMatch(s -> s.getId() == id);

                if (exists) {
                    showError("Student ID already exists.");
                    return;
                }

                studentList.add(new Student(id, name, age));

                idField.clear();
                nameField.clear();
                ageField.clear();

            } catch (NumberFormatException e) {
                showError("ID and age must be valid numbers.");
            }
        });

        deleteButton.setOnAction(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a student first.");
                return;
            }

            studentList.remove(selected);
            gradeList.removeIf(g -> g.getStudent() == selected);

            idField.clear();
            nameField.clear();
            ageField.clear();
        });

        updateButton.setOnAction(event -> {
            Student selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a student first.");
                return;
            }

            String name = nameField.getText().trim();

            try {
                int age = Integer.parseInt(ageField.getText());

                if (name.isEmpty() || age <= 0) {
                    showError("Enter a valid name and age.");
                    return;
                }

                selected.setName(name);
                selected.setAge(age);

                table.refresh();

                idField.clear();
                nameField.clear();
                ageField.clear();

            } catch (NumberFormatException e) {
                showError("Age must be a valid number.");
            }
        });

        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {
                    if (selected != null) {
                        idField.setText(String.valueOf(selected.getId()));
                        nameField.setText(selected.getName());
                        ageField.setText(String.valueOf(selected.getAge()));
                    }
                });

        HBox inputs = new HBox(10, idField, nameField, ageField);
        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                new Label("Student Management"),
                table,
                inputs,
                buttons
        );

        return layout;
    }

    private VBox createTeacherView() {
        TableView<Teacher> table = new TableView<>(teacherList);

        TableColumn<Teacher, Integer> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        TableColumn<Teacher, String> nameColumn =
                new TableColumn<>("Name");
        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        TableColumn<Teacher, String> subjectColumn =
                new TableColumn<>("Subject");
        subjectColumn.setCellValueFactory(
                new PropertyValueFactory<>("subject"));

        table.getColumns().addAll(idColumn, nameColumn, subjectColumn);

        TextField idField = new TextField();
        idField.setPromptText("Teacher ID");

        TextField nameField = new TextField();
        nameField.setPromptText("Teacher Name");

        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.setOnAction(event -> {
            try {
                int id = Integer.parseInt(idField.getText());
                String name = nameField.getText().trim();
                String subject = subjectField.getText().trim();

                if (name.isEmpty() || subject.isEmpty()) {
                    showError("Fill in all fields.");
                    return;
                }

                boolean exists = teacherList.stream()
                        .anyMatch(t -> t.getId() == id);

                if (exists) {
                    showError("Teacher ID already exists.");
                    return;
                }

                teacherList.add(new Teacher(id, name, subject));

                idField.clear();
                nameField.clear();
                subjectField.clear();

            } catch (NumberFormatException e) {
                showError("ID must be a valid number.");
            }
        });

        deleteButton.setOnAction(event -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a teacher first.");
                return;
            }

            teacherList.remove(selected);

            idField.clear();
            nameField.clear();
            subjectField.clear();
        });

        updateButton.setOnAction(event -> {
            Teacher selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a teacher first.");
                return;
            }

            String name = nameField.getText().trim();
            String subject = subjectField.getText().trim();

            if (name.isEmpty() || subject.isEmpty()) {
                showError("Fill in all fields.");
                return;
            }

            selected.setName(name);
            selected.setSubject(subject);

            table.refresh();

            idField.clear();
            nameField.clear();
            subjectField.clear();
        });

        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {
                    if (selected != null) {
                        idField.setText(String.valueOf(selected.getId()));
                        nameField.setText(selected.getName());
                        subjectField.setText(selected.getSubject());
                    }
                });

        HBox inputs = new HBox(10, idField, nameField, subjectField);
        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                new Label("Teacher Management"),
                table,
                inputs,
                buttons
        );

        return layout;
    }

    private VBox createGradeView() {
        TableView<Grade> table = new TableView<>(gradeList);

        TableColumn<Grade, Integer> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        TableColumn<Grade, String> studentColumn =
                new TableColumn<>("Student");
        studentColumn.setCellValueFactory(
                new PropertyValueFactory<>("studentName"));

        TableColumn<Grade, String> subjectColumn =
                new TableColumn<>("Subject");
        subjectColumn.setCellValueFactory(
                new PropertyValueFactory<>("subject"));

        TableColumn<Grade, Double> scoreColumn =
                new TableColumn<>("Score");
        scoreColumn.setCellValueFactory(
                new PropertyValueFactory<>("score"));

        table.getColumns().addAll(
                idColumn, studentColumn, subjectColumn, scoreColumn);

        TextField idField = new TextField();
        idField.setPromptText("Grade ID");

        TextField studentIdField = new TextField();
        studentIdField.setPromptText("Student ID");

        TextField subjectField = new TextField();
        subjectField.setPromptText("Subject");

        TextField scoreField = new TextField();
        scoreField.setPromptText("Score / 20");

        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        addButton.setOnAction(event -> {
            try {
                int id = Integer.parseInt(idField.getText());
                int studentId = Integer.parseInt(studentIdField.getText());
                double score = Double.parseDouble(scoreField.getText());

                String subject = subjectField.getText().trim();

                if (subject.isEmpty() || score < 0 || score > 20) {
                    showError("Enter a subject and a score between 0 and 20.");
                    return;
                }

                boolean exists = gradeList.stream()
                        .anyMatch(g -> g.getId() == id);

                if (exists) {
                    showError("Grade ID already exists.");
                    return;
                }

                Student student = studentList.stream()
                        .filter(s -> s.getId() == studentId)
                        .findFirst()
                        .orElse(null);

                if (student == null) {
                    showError("Student not found.");
                    return;
                }

                gradeList.add(new Grade(id, student, subject, score));

                idField.clear();
                studentIdField.clear();
                subjectField.clear();
                scoreField.clear();

            } catch (NumberFormatException e) {
                showError("Enter valid numeric values.");
            }
        });

        deleteButton.setOnAction(event -> {
            Grade selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a grade first.");
                return;
            }

            gradeList.remove(selected);

            idField.clear();
            studentIdField.clear();
            subjectField.clear();
            scoreField.clear();
        });

        updateButton.setOnAction(event -> {
            Grade selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Select a grade first.");
                return;
            }

            try {
                int studentId = Integer.parseInt(studentIdField.getText());
                double score = Double.parseDouble(scoreField.getText());

                String subject = subjectField.getText().trim();

                if (subject.isEmpty() || score < 0 || score > 20) {
                    showError("Enter a subject and a score between 0 and 20.");
                    return;
                }

                Student student = studentList.stream()
                        .filter(s -> s.getId() == studentId)
                        .findFirst()
                        .orElse(null);

                if (student == null) {
                    showError("Student not found.");
                    return;
                }

                selected.setStudent(student);
                selected.setSubject(subject);
                selected.setScore(score);

                table.refresh();

                idField.clear();
                studentIdField.clear();
                subjectField.clear();
                scoreField.clear();

            } catch (NumberFormatException e) {
                showError("Enter valid numeric values.");
            }
        });

        table.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, selected) -> {
                    if (selected != null) {
                        idField.setText(String.valueOf(selected.getId()));
                        studentIdField.setText(
                                String.valueOf(selected.getStudent().getId()));
                        subjectField.setText(selected.getSubject());
                        scoreField.setText(String.valueOf(selected.getScore()));
                    }
                });

        HBox inputs = new HBox(
                10, idField, studentIdField, subjectField, scoreField);

        HBox buttons = new HBox(
                10, addButton, updateButton, deleteButton);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.getChildren().addAll(
                new Label("Grade Management"),
                table,
                inputs,
                buttons
        );

        return layout;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}