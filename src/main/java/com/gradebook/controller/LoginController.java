package com.gradebook.controller;

import com.gradebook.dao.UserDAO;
import com.gradebook.main.App;
import com.gradebook.model.User;
import com.gradebook.model.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    void handleLoginButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Будь ласка, заповніть всі поля!");
            return;
        }

        User loggedInUser = userDAO.authenticate(username, password);

        if (loggedInUser != null) {
            UserSession.setCurrentUser(loggedInUser);
            try {
                // Перевіряємо роль і відкриваємо потрібне вікно
                if (loggedInUser.getRole().equals("ADMIN")) {
                    App.changeScene("/com/gradebook/view/AdminView.fxml", "Панель Адміністратора");
                } else if (loggedInUser.getRole().equals("TEACHER")) {
                    // ТЕПЕР ВЧИТЕЛЬ СПОЧАТКУ ОБИРАЄ КЛАС (ГРУПУ)
                    App.changeScene("/com/gradebook/view/TeacherGroupsView.fxml", "Вибір класу");
                } else if (loggedInUser.getRole().equals("STUDENT")) {
                    App.changeScene("/com/gradebook/view/StudentView.fxml", "Кабінет Студента");
                }
            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setStyle("-fx-text-fill: red;");
                errorLabel.setText("Помилка завантаження вікна!");
            }
        } else {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText("Невірний логін або пароль!");
        }
    }
}