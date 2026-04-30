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
import javafx.scene.control.Alert.AlertType;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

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

        // Очищаємо статус на старті
        statusLabel.setText("");
        statusLabel.setStyle("-fx-background-color: transparent;");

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
                    newGroupField.setPromptText("Введіть клас");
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

    // --- ЛОГІКА ПОШУКУ ТА ФІЛЬТРАЦІЇ ---
    private void setupSearch(ObservableList<User> userList) {
        FilteredList<User> filteredData = new FilteredList<>(userList, b -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(user -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (user.getUsername() != null && user.getUsername().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (user.getRole() != null && user.getRole().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (user.getSubject() != null && user.getSubject().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (user.getStudentGroup() != null && user.getStudentGroup().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }

                return false;
            });
        });

        SortedList<User> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(userTable.comparatorProperty());
        userTable.setItems(sortedData);
    }

    // --- Зручний метод для красивих повідомлень ---
    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        if (isError) {
            // Червоний стиль (Помилка)
            statusLabel.setStyle("-fx-text-fill: #D8000C; " +
                    "-fx-background-color: #FFBABA; " +
                    "-fx-border-color: #D8000C; " +
                    "-fx-padding: 8px 15px; " +
                    "-fx-background-radius: 5px; " +
                    "-fx-border-radius: 5px; " +
                    "-fx-font-weight: bold;");
        } else {
            // Зелений стиль (Успіх)
            statusLabel.setStyle("-fx-text-fill: #270; " +
                    "-fx-background-color: #DFF2BF; " +
                    "-fx-border-color: #270; " +
                    "-fx-padding: 8px 15px; " +
                    "-fx-background-radius: 5px; " +
                    "-fx-border-radius: 5px; " +
                    "-fx-font-weight: bold;");
        }
    }

    @FXML
    void handleAddUser(ActionEvent event) {
        String username = newUsernameField.getText().trim();
        String password = newPasswordField.getText().trim();
        String role = roleComboBox.getValue();
        String subject = null;
        String studentGroup = null;

        if (username.isEmpty() || password.isEmpty() || role == null) {
            showStatus("Помилка: Заповніть всі поля!", true);
            return;
        }

        if ("TEACHER".equals(role)) {
            subject = (newSubjectField != null) ? newSubjectField.getText().trim() : null;
            if (subject == null || subject.isEmpty()) {
                showStatus("Помилка: Вкажіть предмет!", true);
                return;
            }
        } else if ("STUDENT".equals(role)) {
            studentGroup = (newGroupField != null) ? newGroupField.getText().trim() : null;
            if (studentGroup == null || studentGroup.isEmpty()) {
                showStatus("Помилка: Вкажіть клас!", true);
                return;
            }
        }

        boolean isAdded = userDAO.addUser(username, password, role, subject, studentGroup);

        if (isAdded) {
            showStatus("Користувача додано!", false);
            newUsernameField.clear();
            newPasswordField.clear();
            if (newSubjectField != null) newSubjectField.clear();
            if (newGroupField != null) newGroupField.clear();
            loadUsers();
        } else {
            showStatus("Помилка: Логін вже зайнятий.", true);
        }
    }

    @FXML
    void handleDeleteSelectedUser(ActionEvent event) {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showStatus("Оберіть користувача!", true);
            return;
        }

        String currentAdmin = com.gradebook.model.UserSession.getCurrentUser().getUsername();
        if (selectedUser.getUsername().equals(currentAdmin)) {
            showStatus("Не можна видалити себе!", true);
            return;
        }

        // Залишаємо вікно підтвердження для безпеки
        Alert confirmAlert = new Alert(AlertType.CONFIRMATION);
        confirmAlert.setTitle("Підтвердження дії");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Ви дійсно хочете назавжди видалити користувача '" + selectedUser.getUsername() + "'?");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {

            // Якщо адмін натиснув "ОК", видаляємо
            if (userDAO.deleteUser(selectedUser.getUsername())) {
                showStatus("Користувача видалено!", false);
                loadUsers();
            } else {
                showStatus("Помилка видалення.", true);
            }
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
}