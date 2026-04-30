package com.gradebook.controller;

import com.gradebook.model.Grade;
import com.gradebook.model.UserSession;
import com.gradebook.dao.GradeDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class TeacherController {
    @FXML private TextField studentField;
    @FXML private TextField subjectField;
    @FXML private TextField gradeField;
    @FXML private TextField controlTypeField;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;
    @FXML private Label groupTitleLabel; // Додай цей Label у Scene Builder, щоб показувати назву класу

    @FXML private TableView<Grade> gradeTable;
    @FXML private TableColumn<Grade, String> colStudent;
    @FXML private TableColumn<Grade, String> colGroup;
    @FXML private TableColumn<Grade, String> colSubject;
    @FXML private TableColumn<Grade, Double> colGrade;
    @FXML private TableColumn<Grade, String> colDate;

    private GradeDAO gradeDAO = new GradeDAO();

    @FXML
    public void initialize() {
        colStudent.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentUsername()));
        colSubject.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSubject()));
        colGrade.setCellValueFactory(cellData -> new SimpleObjectProperty<>(cellData.getValue().getGradeValue()));

        colGrade.setCellFactory(column -> new TableCell<Grade, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(item.intValue()));
                }
            }
        });

        if (colDate != null) colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDate()));
        if (colGroup != null) colGroup.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentGroup()));

        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Логіка вибору рядка
        gradeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                studentField.setText(newSelection.getStudentUsername());
                gradeField.setText(String.valueOf((int)newSelection.getGradeValue()));
                if (controlTypeField != null && newSelection.getControlType() != null) {
                    controlTypeField.setText(newSelection.getControlType());
                }
                studentField.setDisable(true);
            }
        });

        // Скасування вибору (ESC та клік по фону)
        gradeTable.addEventFilter(MouseEvent.MOUSE_CLICKED, event -> {
            if (event.getTarget() instanceof javafx.scene.layout.Region &&
                    ((javafx.scene.layout.Region)event.getTarget()).getStyleClass().contains("table-view")) {
                clearFieldsAndSelection();
            }
        });

        gradeTable.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                clearFieldsAndSelection();
            }
        });

        // Налаштування полів предмета та групи
        String teacherSubject = UserSession.getCurrentUser().getSubject();
        subjectField.setText(teacherSubject != null ? teacherSubject : "Предмет не задано!");
        subjectField.setDisable(true);

        if (groupTitleLabel != null) {
            groupTitleLabel.setText("Клас: " + UserSession.getCurrentGroup());
        }

        loadGrades();
    }

    private void loadGrades() {
        String teacherSubject = UserSession.getCurrentUser().getSubject();
        String selectedGroup = UserSession.getCurrentGroup();

        List<Grade> allGrades = gradeDAO.getAllGrades();

        // Фільтруємо дані: тільки предмет вчителя ТА тільки обрана група
        List<Grade> myGrades = allGrades.stream()
                .filter(grade -> teacherSubject != null && teacherSubject.equalsIgnoreCase(grade.getSubject()))
                .filter(grade -> selectedGroup != null && selectedGroup.equalsIgnoreCase(grade.getStudentGroup()))
                .collect(Collectors.toList());

        ObservableList<Grade> dataList = FXCollections.observableArrayList(myGrades);
        setupSearch(dataList);
    }

    private void setupSearch(ObservableList<Grade> dataList) {
        FilteredList<Grade> filteredData = new FilteredList<>(dataList, b -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(grade -> {
                if (newValue == null || newValue.isEmpty()) return true;
                return grade.getStudentUsername().toLowerCase().contains(newValue.toLowerCase());
            });
        });

        SortedList<Grade> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(gradeTable.comparatorProperty());
        gradeTable.setItems(sortedData);
    }

    @FXML
    void handleBack(javafx.event.ActionEvent event) {
        UserSession.setCurrentGroup(null); // Очищаємо вибір групи
        try {
            com.gradebook.main.App.changeScene("/com/gradebook/view/TeacherGroupsView.fxml", "Вибір класу");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleAddGrade(javafx.event.ActionEvent event) {
        String student = studentField.getText().trim();
        String subject = subjectField.getText().trim();
        String gradeStr = gradeField.getText().trim();
        String controlType = (controlTypeField != null && !controlTypeField.getText().trim().isEmpty())
                ? controlTypeField.getText().trim() : "Оцінка";

        if (student.isEmpty() || gradeStr.isEmpty()) {
            showStatus("Помилка: Заповніть всі поля!", true);
            return;
        }

        try {
            int gradeValue = Integer.parseInt(gradeStr);
            if (gradeValue < 1 || gradeValue > 12) {
                showStatus("Помилка: Оцінка від 1 до 12!", true);
                return;
            }

            boolean isAdded = gradeDAO.addGrade(student, subject, gradeValue, controlType,
                    UserSession.getCurrentUser().getUsername(),
                    LocalDate.now().toString());

            if (isAdded) {
                showStatus("Успішно додано!", false);
                clearFieldsAndSelection();
                loadGrades();
            } else {
                showStatus("Помилка: студента не знайдено!", true);
            }
        } catch (NumberFormatException e) {
            showStatus("Помилка: Введіть число!", true);
        }
    }

    @FXML
    void handleUpdateGrade(javafx.event.ActionEvent event) {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Помилка: Оберіть оцінку!", true);
            return;
        }

        try {
            int newGrade = Integer.parseInt(gradeField.getText().trim());
            String newType = (controlTypeField != null && !controlTypeField.getText().trim().isEmpty())
                    ? controlTypeField.getText().trim() : "Оцінка";

            if (gradeDAO.updateGrade(selected.getId(), newGrade, newType)) {
                showStatus("Оновлено!", false);
                clearFieldsAndSelection();
                loadGrades();
            }
        } catch (NumberFormatException e) {
            showStatus("Помилка числа!", true);
        }
    }

    private void clearFieldsAndSelection() {
        studentField.clear();
        studentField.setDisable(false);
        gradeField.clear();
        if (controlTypeField != null) controlTypeField.clear();
        gradeTable.getSelectionModel().clearSelection();
        statusLabel.setText("");
        statusLabel.setStyle("");
    }

    @FXML
    void handleDeleteSelectedGrade(javafx.event.ActionEvent event) {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            gradeDAO.deleteGrade(selected.getId());
            loadGrades();
            clearFieldsAndSelection();
            showStatus("Видалено.", false);
        }
    }

    @FXML
    void handleLogout(javafx.event.ActionEvent event) {
        UserSession.cleanUserSession();
        try {
            com.gradebook.main.App.changeScene("/com/gradebook/view/LoginView.fxml", "Авторизація");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #D8000C; -fx-background-color: #FFBABA; -fx-padding: 8px;"
                : "-fx-text-fill: #270; -fx-background-color: #DFF2BF; -fx-padding: 8px;");
    }
}