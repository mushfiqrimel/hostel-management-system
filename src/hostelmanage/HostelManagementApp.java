package hostelmanage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HostelManagementApp extends Application {

    private final HostelManager manager = new HostelManager();
    private final AllocationStorage storage = new FileAllocationStorage();
    private final ObservableList<String> view = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {

        // -------- INPUT FIELDS --------
        TextField id = new TextField();
        id.setPromptText("Student ID");

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField dept = new TextField();
        dept.setPromptText("Department");

        TextField room = new TextField();
        room.setPromptText("Room Number");

        TextField searchId = new TextField();
        searchId.setPromptText("Enter Student ID");

        // -------- BUTTONS --------
        Button add = new Button("Add Student");
        Button search = new Button("Search");
        Button remove = new Button("Remove");
        Button payment = new Button("Payment Due");
        Button save = new Button("Save");
        Button load = new Button("Load");

        ListView<String> list = new ListView<>(view);

        // -------- ADD STUDENT --------
        add.setOnAction(e -> {
            String studentId = id.getText().trim();
            String studentName = name.getText().trim();
            String department = dept.getText().trim();
            String roomNumber = room.getText().trim();

            if (studentId.isEmpty() || studentName.isEmpty()
                    || department.isEmpty() || roomNumber.isEmpty()) {
                alert(Alert.AlertType.WARNING,
                        "Please fill in all fields (ID, Name, Department, Room).");
                return;
            }

            if (manager.exists(studentId)) {
                alert(Alert.AlertType.WARNING, "Student ID already exists!");
                return;
            }

            try {
                Student s = new Student(studentId, studentName, department, new Room(roomNumber));
                manager.addStudent(s);
                refresh();

                id.clear();
                name.clear();
                dept.clear();
                room.clear();
                id.requestFocus();
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.ERROR, ex.getMessage());
            }
        });

        // -------- SEARCH STUDENT --------
        search.setOnAction(e -> {
            String targetId = searchId.getText().trim();
            if (targetId.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Please enter a Student ID to search.");
                return;
            }

            Student s = manager.findById(targetId);
            if (s != null) {
                alert(Alert.AlertType.INFORMATION, s.getDisplayInfo());
            } else {
                alert(Alert.AlertType.WARNING, "Student not found!");
            }
        });

        // -------- REMOVE STUDENT --------
        remove.setOnAction(e -> {
            String targetId = searchId.getText().trim();
            if (targetId.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Please enter a Student ID to remove.");
                return;
            }

            Student s = manager.findById(targetId);
            if (s == null) {
                alert(Alert.AlertType.WARNING, "Student not found!");
                return;
            }

            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Remove student " + s.getId() + " (" + s.getName() + ")?",
                    ButtonType.YES, ButtonType.NO
            );
            confirm.setHeaderText(null);
            Optional<ButtonType> result = confirm.showAndWait();

            if (result.isPresent() && result.get() == ButtonType.YES) {
                manager.removeStudent(s.getId());
                refresh();
                searchId.clear();
                alert(Alert.AlertType.INFORMATION, "Student removed successfully.");
            }
        });

        // -------- PAYMENT DUE --------
        payment.setOnAction(e -> {
            TextInputDialog idDialog = new TextInputDialog(searchId.getText().trim());
            idDialog.setTitle("Payment Due");
            idDialog.setHeaderText("Enter student ID:");
            idDialog.setContentText("Student ID:");

            Optional<String> idResult = idDialog.showAndWait();
            if (idResult.isEmpty()) {
                return;
            }

            String sid = idResult.get().trim();
            if (sid.isEmpty()) {
                alert(Alert.AlertType.WARNING, "Student ID cannot be empty.");
                return;
            }

            Student s = manager.findById(sid);
            if (s == null) {
                alert(Alert.AlertType.WARNING, "Student not found!");
                return;
            }

            TextInputDialog mealDialog = new TextInputDialog();
            mealDialog.setTitle("Payment Due");
            mealDialog.setHeaderText("Enter number of meals for " + s.getName()
                    + "\n(Total = meals × " + Student.MEAL_RATE
                    + " + " + Student.MONTHLY_RENT + " rent + "
                    + Student.UTILITY_BILL + " utility)");
            mealDialog.setContentText("Meals:");

            Optional<String> mealResult = mealDialog.showAndWait();
            if (mealResult.isEmpty()) {
                return;
            }

            try {
                int meals = Integer.parseInt(mealResult.get().trim());
                s.calculatePaymentDue(meals);
                refresh();
                alert(Alert.AlertType.INFORMATION,
                        "Payment due updated to " + s.getPaymentDue() + " Tk.");
            } catch (NumberFormatException ex) {
                alert(Alert.AlertType.ERROR, "Please enter a valid whole number of meals.");
            } catch (ArithmeticException ex) {
                alert(Alert.AlertType.ERROR, "Number of meals is too large.");
            } catch (IllegalArgumentException ex) {
                alert(Alert.AlertType.ERROR, ex.getMessage());
            }
        });

        // -------- SAVE --------
        save.setOnAction(e -> {
            try {
                List<Student> students = manager.getStudents();
                storage.save(students);
                alert(Alert.AlertType.INFORMATION,
                        "Saved " + students.size() + " student(s) successfully.");
            } catch (IOException ex) {
                alert(Alert.AlertType.ERROR, "Error saving data: " + ex.getMessage());
            }
        });

        // -------- LOAD --------
        load.setOnAction(e -> {
            try {
                List<Student> loaded = storage.load();
                manager.replaceAll(loaded);
                refresh();
                alert(Alert.AlertType.INFORMATION,
                        loaded.isEmpty()
                                ? "No saved student records found."
                                : "Loaded " + loaded.size() + " student(s) successfully.");
            } catch (IOException | IllegalArgumentException ex) {
                alert(Alert.AlertType.ERROR, "Error loading data: " + ex.getMessage());
            }
        });

        // -------- LAYOUT --------
        HBox searchRemoveBox = new HBox(10, search, remove);
        HBox saveLoadBox = new HBox(10, save, load);
        VBox.setVgrow(list, Priority.ALWAYS);

        VBox root = new VBox(8,
                id, name, dept, room,
                add,
                searchId,
                searchRemoveBox,
                payment,
                saveLoadBox,
                list
        );
        root.setPadding(new Insets(12));

        stage.setTitle("Hostel Management System");
        stage.setScene(new Scene(root, 540, 650));
        stage.show();
    }

    // -------- REFRESH LIST --------
    private void refresh() {
        view.clear();
        for (Student s : manager.getStudents()) {
            view.add(s.getDisplayInfo());
        }
    }

    // -------- ALERT --------
    private void alert(Alert.AlertType type, String msg) {
        Alert a = new Alert(type);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}