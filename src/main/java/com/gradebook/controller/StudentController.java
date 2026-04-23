package com.gradebook.controller;

import com.gradebook.model.Grade;
import com.gradebook.model.UserSession;
import com.gradebook.dao.GradeDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentController {

    @FXML private Label welcomeLabel;
    @FXML private VBox subjectsListContainer;
    @FXML private VBox subjectDetailsContainer;
    @FXML private VBox subjectsContainer;
    @FXML private Label detailSubjectLabel;
    @FXML private TableView<Grade> gradesTable;
    @FXML private TableColumn<Grade, String> colDate;
    @FXML private TableColumn<Grade, Number> colGrade;

    private String currentSubjectName = "";

    @FXML
    public void initialize() {
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colGrade.setCellValueFactory(new PropertyValueFactory<>("gradeValue"));
        gradesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colGrade.setCellFactory(column -> new TableCell<Grade, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(item.intValue()));
                }
            }
        });

        if (UserSession.getCurrentUser() != null) {
            String currentStudent = UserSession.getCurrentUser().getUsername();
            welcomeLabel.setText("Студент: " + currentStudent);
            loadAndBuildSubjectCards(currentStudent);
        }
    }

    private void loadAndBuildSubjectCards(String studentUsername) {
        subjectsContainer.getChildren().clear();
        GradeDAO gradeDAO = new GradeDAO();
        List<Grade> allGrades = gradeDAO.getStudentGrades(studentUsername);

        Map<String, List<Grade>> gradesBySubject = new HashMap<>();
        for (Grade g : allGrades) {
            gradesBySubject.computeIfAbsent(g.getSubject(), k -> new ArrayList<>()).add(g);
        }

        for (Map.Entry<String, List<Grade>> entry : gradesBySubject.entrySet()) {
            String subjectName = entry.getKey();
            List<Grade> subjectGrades = entry.getValue();

            String teacherName = "Не вказано";
            double sum = 0;
            for (Grade g : subjectGrades) {
                if (g.getTeacherUsername() != null) teacherName = g.getTeacherUsername();
                sum += g.getGradeValue();
            }

            double average = subjectGrades.isEmpty() ? 0 : sum / subjectGrades.size();
            String averageFormatted = String.format("%.1f", average);

            VBox card = new VBox(5);
            card.getStyleClass().add("subject-card");

            Label lblSubject = new Label(subjectName);
            lblSubject.getStyleClass().add("subject-title");

            Label lblTeacher = new Label("Викладач: " + teacherName);
            lblTeacher.getStyleClass().add("teacher-name");

            Label lblAverage = new Label("Середній бал: " + averageFormatted);
            lblAverage.setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9; -fx-font-size: 14px;");

            card.getChildren().addAll(lblSubject, lblTeacher, lblAverage);
            card.setOnMouseClicked(event -> showSubjectDetails(subjectName, subjectGrades, averageFormatted));

            subjectsContainer.getChildren().add(card);
        }
    }

    private void showSubjectDetails(String subject, List<Grade> grades, String averageFormatted) {
        this.currentSubjectName = subject; // Запам'ятовуємо назву предмета для експорту
        detailSubjectLabel.setText("Предмет: " + subject + " (Середній бал: " + averageFormatted + ")");

        ObservableList<Grade> observableGrades = FXCollections.observableArrayList(grades);
        gradesTable.setItems(observableGrades);

        subjectsListContainer.setVisible(false);
        subjectsListContainer.setManaged(false);
        subjectDetailsContainer.setVisible(true);
        subjectDetailsContainer.setManaged(true);
    }

    @FXML
    void handleExportToExcel(ActionEvent event) {
        if (gradesTable.getItems().isEmpty()) {
            showAlert("Експорт", "Немає оцінок для експорту!", Alert.AlertType.WARNING);
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Зберегти звіт");
        fileChooser.setInitialFileName(currentSubjectName + "_Grades.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV файли (*.csv)", "*.csv"));

        File file = fileChooser.showSaveDialog(gradesTable.getScene().getWindow());

        if (file != null) {
            try (FileOutputStream fos = new FileOutputStream(file);
                 OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

                // Додаємо BOM (Byte Order Mark), щоб Excel розумів UTF-8 (українські літери)
                fos.write(0xef);
                fos.write(0xbb);
                fos.write(0xbf);

                // Заголовки таблиці (розділювач - крапка з комою для Excel)
                osw.write("Дата виставлення;Оцінка\n");

                for (Grade grade : gradesTable.getItems()) {
                    String line = String.format("%s;%d\n",
                            grade.getDate(),
                            (int) grade.getGradeValue());
                    osw.write(line);
                }

                showAlert("Успіх", "Дані успішно експортовано у файл:\n" + file.getName(), Alert.AlertType.INFORMATION);

            } catch (Exception e) {
                showAlert("Помилка", "Не вдалося зберегти файл: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    void handleBackToList(ActionEvent event) {
        subjectDetailsContainer.setVisible(false);
        subjectDetailsContainer.setManaged(false);
        subjectsListContainer.setVisible(true);
        subjectsListContainer.setManaged(true);
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            com.gradebook.main.App.changeScene("/com/gradebook/view/LoginView.fxml", "Авторизація");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}