package com.gradebook.controller;

import com.gradebook.dao.UserDAO;
import com.gradebook.main.App;
import com.gradebook.model.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;

public class AdminController {

    @FXML
    private TableView<User> userTable;
    @FXML
    private TableColumn<User, Integer> colId;
    @FXML
    private TableColumn<User, String> colUsername;
    @FXML
    private TableColumn<User, String> colRole;
    @FXML
    private TableColumn<User, String> colSubject;
    @FXML
    private TableColumn<User, String> colGroup;

    // --- ПОЛЕ ПОШУКУ ---
    @FXML
    private TextField searchField;

    // ЕЛЕМЕНТИ ФОРМИ ДОДАВАННЯ
    @FXML
    private TextField newUsernameField;
    @FXML
    private TextField newPasswordField;
    @FXML
    private ComboBox<String> roleComboBox;
    @FXML
    private TextField newSubjectField;
    @FXML
    private TextField newGroupField;
    @FXML
    private Label statusLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        // Налаштовуємо колонки
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getId()));
        colUsername.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUsername()));
        colRole.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getRole()));

        if (colSubject != null) {
            colSubject.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getSubject()));
        }

        if (colGroup != null) {
            colGroup.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStudentGroup()));
        }

        // Прибираємо пусту колонку справа
        userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Заповнюємо випадаючий список ролей
        roleComboBox.setItems(FXCollections.observableArrayList("STUDENT", "TEACHER", "ADMIN"));

        // Приховуємо додаткові поля за замовчуванням
        if (newSubjectField != null) newSubjectField.setVisible(false);
        if (newGroupField != null) newGroupField.setVisible(false);

        // Динамічна логіка показу полів залежно від ролі
        roleComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if ("TEACHER".equals(newValue)) {
                if (newSubjectField != null) {
                    newSubjectField.setVisible(true);
                    newSubjectField.setPromptText("Введіть предмет");
                }
                if (newGroupField != null) newGroupField.setVisible(false);
            } else if ("STUDENT".equals(newValue)) {
                if (newGroupField != null) {
                    newGroupField.setVisible(true);
                    newGroupField.setPromptText("Введіть групу (напр. КН-21)");
                }
                if (newSubjectField != null) newSubjectField.setVisible(false);
            } else {
                if (newSubjectField != null) newSubjectField.setVisible(false);
                if (newGroupField != null) newGroupField.setVisible(false);
            }
        });

        // Завантажуємо дані з бази
        loadUsers();
    }

    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        ObservableList<User> userList = FXCollections.observableArrayList(users);

        // Налаштовуємо пошукову систему
        setupSearch(userList);
    }

    // --- НОВИЙ МЕТОД: ЛОГІКА ПОШУКУ ТА ФІЛЬТРАЦІЇ ---
    private void setupSearch(ObservableList<User> userList) {
        FilteredList<User> filteredData = new FilteredList<>(userList, b -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(user -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                // Пошук за логіном
                if (user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Пошук за роллю
                else if (user.getRole() != null && user.getRole().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Пошук за предметом
                else if (user.getSubject() != null && user.getSubject().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Пошук за групою
                else if (user.getStudentGroup() != null && user.getStudentGroup().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }

                return false;
            });
        });

        SortedList<User> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(userTable.comparatorProperty());
        userTable.setItems(sortedData);
    }

    @FXML
    void handleAddUser(ActionEvent event) {
        String username = newUsernameField.getText().trim();
        String password = newPasswordField.getText().trim();
        String role = roleComboBox.getValue();
        String subject = null;
        String studentGroup = null;

        if (username.isEmpty() || password.isEmpty() || role == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: заповніть всі поля!");
            return;
        }

        if ("TEACHER".equals(role)) {
            subject = (newSubjectField != null) ? newSubjectField.getText().trim() : null;
            if (subject == null || subject.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка: вкажіть предмет!");
                return;
            }
        } else if ("STUDENT".equals(role)) {
            studentGroup = (newGroupField != null) ? newGroupField.getText().trim() : null;
            if (studentGroup == null || studentGroup.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка: вкажіть групу!");
                return;
            }
        }

        boolean isAdded = userDAO.addUser(username, password, role, subject, studentGroup);

        if (isAdded) {
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Користувача додано!");
            newUsernameField.clear();
            newPasswordField.clear();
            if (newSubjectField != null) newSubjectField.clear();
            if (newGroupField != null) newGroupField.clear();
            loadUsers();
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: логін вже зайнятий.");
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            App.changeScene("/com/gradebook/view/LoginView.fxml", "Електронний журнал - Авторизація");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleDeleteSelectedUser(ActionEvent event) {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Оберіть користувача!");
            return;
        }

        String currentAdmin = com.gradebook.model.UserSession.getCurrentUser().getUsername();
        if (selectedUser.getUsername().equals(currentAdmin)) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Не можна видалити себе!");
            return;
        }

        if (userDAO.deleteUser(selectedUser.getUsername())) {
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Користувача видалено!");
            loadUsers();
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка видалення.");
        }
    }
}