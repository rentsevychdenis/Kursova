package com.gradebook.main;

import com.gradebook.dao.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image; // Додано імпорт для іконки
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;

        DatabaseConnection.initializeDatabase();

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/com/gradebook/view/LoginView.fxml"));
        Parent root = fxmlLoader.load();

        Scene scene = new Scene(root, 400, 300);

        // --- ДОДАЄМО ІКОНКУ ВІКНА ---
        try {
            // Шукаємо файл icon.png у папці src/main/resources/images/
            Image applicationIcon = new Image(getClass().getResourceAsStream("/images/logo.png"));
            stage.getIcons().add(applicationIcon);
        } catch (Exception e) {
            System.out.println("Помилка завантаження іконки. Перевірте, чи існує файл src/main/resources/images/logo.png");
        }
        // -----------------------------

        stage.setTitle("Електронний журнал успішності - Авторизація");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void changeScene(String fxmlFile, String title) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxmlFile));
        Parent root = fxmlLoader.load();
        primaryStage.setTitle(title);
        primaryStage.setScene(new Scene(root));
    }

    public static void main(String[] args) {
        launch();
    }
}