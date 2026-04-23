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

    @FXML private ComboBox<String> groupFilterComboBox;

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

        // Форматуємо колонку, щоб оцінки відображались без ".0" (як цілі числа)
        colGrade.setCellFactory(column -> new TableCell<Grade, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(item.intValue())); // Відкидаємо дробову частину для краси
                }
            }
        });

        if (colDate != null) {
            colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDate()));
        }

        if (colGroup != null) {
            colGroup.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStudentGroup()));
        }

        gradeTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // --- НОВЕ: ЛОГІКА ВИБОРУ РЯДКА ДЛЯ ОНОВЛЕННЯ ---
        gradeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                studentField.setText(newSelection.getStudentUsername());
                gradeField.setText(String.valueOf((int)newSelection.getGradeValue()));
                if (controlTypeField != null && newSelection.getControlType() != null) {
                    controlTypeField.setText(newSelection.getControlType());
                }
                studentField.setDisable(true); // Блокуємо зміну логіна при редагуванні
            }
        });

        String teacherSubject = UserSession.getCurrentUser().getSubject();
        if (teacherSubject != null && !teacherSubject.isEmpty()) {
            subjectField.setText(teacherSubject);
        } else {
            subjectField.setText("Предмет не задано!");
        }

        subjectField.setDisable(true);
        subjectField.setStyle("-fx-opacity: 1; -fx-background-color: #e0e0e0;");

        loadGrades();
    }

    private void loadGrades() {
        String teacherSubject = UserSession.getCurrentUser().getSubject();
        List<Grade> allGrades = gradeDAO.getAllGrades();

        List<Grade> myGrades = allGrades.stream()
                .filter(grade -> teacherSubject != null && teacherSubject.equalsIgnoreCase(grade.getSubject()))
                .collect(Collectors.toList());

        if (groupFilterComboBox != null) {
            List<String> uniqueGroups = myGrades.stream()
                    .map(Grade::getStudentGroup)
                    .distinct()
                    .collect(Collectors.toList());

            uniqueGroups.add(0, "Всі групи");
            String currentSelection = groupFilterComboBox.getValue();
            groupFilterComboBox.setItems(FXCollections.observableArrayList(uniqueGroups));

            if (currentSelection != null && uniqueGroups.contains(currentSelection)) {
                groupFilterComboBox.setValue(currentSelection);
            } else {
                groupFilterComboBox.setValue("Всі групи");
            }
        }

        ObservableList<Grade> dataList = FXCollections.observableArrayList(myGrades);
        setupSearch(dataList);
    }

    private void setupSearch(ObservableList<Grade> dataList) {
        FilteredList<Grade> filteredData = new FilteredList<>(dataList, b -> true);

        Runnable updatePredicate = () -> {
            String searchText = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
            String selectedGroup = groupFilterComboBox != null ? groupFilterComboBox.getValue() : "Всі групи";

            filteredData.setPredicate(grade -> {
                boolean matchesGroup = true;
                if (selectedGroup != null && !selectedGroup.equals("Всі групи")) {
                    matchesGroup = selectedGroup.equals(grade.getStudentGroup());
                }

                boolean matchesText = true;
                if (!searchText.isEmpty()) {
                    matchesText = (grade.getStudentUsername() != null && grade.getStudentUsername().toLowerCase().contains(searchText));
                }

                return matchesGroup && matchesText;
            });
        };

        searchField.textProperty().addListener((observable, oldValue, newValue) -> updatePredicate.run());

        if (groupFilterComboBox != null) {
            groupFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updatePredicate.run());
        }

        SortedList<Grade> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(gradeTable.comparatorProperty());
        gradeTable.setItems(sortedData);
    }

    @FXML
    void handleAddGrade(javafx.event.ActionEvent event) {
        String student = studentField.getText().trim();
        String subject = subjectField.getText().trim();
        String gradeStr = gradeField.getText().trim();

        String controlType = (controlTypeField != null && !controlTypeField.getText().trim().isEmpty())
                ? controlTypeField.getText().trim() : "Оцінка";

        if (student.isEmpty() || subject.isEmpty() || subject.equals("Предмет не задано!") || gradeStr.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: Заповніть всі поля!");
            return;
        }

        try {
            int gradeValue = Integer.parseInt(gradeStr);

            if (gradeValue < 1 || gradeValue > 12) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка: Оцінка має бути від 1 до 12!");
                return;
            }

            String currentTeacher = UserSession.getCurrentUser().getUsername();
            String currentDate = LocalDate.now().toString();

            boolean isAdded = gradeDAO.addGrade(student, subject, gradeValue, controlType, currentTeacher, currentDate);

            if (isAdded) {
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Успішно додано!");
                clearFields(); // Очищаємо поля після успішного додавання
                loadGrades();
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка: студента не знайдено!");
            }
        } catch (NumberFormatException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: Введіть ціле число (без крапок і ком)!");
        }
    }

    // --- НОВЕ: МЕТОД ДЛЯ ОНОВЛЕННЯ ОЦІНКИ ---
    @FXML
    void handleUpdateGrade(javafx.event.ActionEvent event) {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: Оберіть оцінку в таблиці!");
            return;
        }

        try {
            int newGrade = Integer.parseInt(gradeField.getText().trim());
            if (newGrade < 1 || newGrade > 12) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка: Оцінка має бути від 1 до 12!");
                return;
            }

            String newType = (controlTypeField != null && !controlTypeField.getText().trim().isEmpty())
                    ? controlTypeField.getText().trim() : "Оцінка";

            boolean success = gradeDAO.updateGrade(selected.getId(), newGrade, newType);

            if (success) {
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Оцінку успішно змінено!");
                clearFields();
                loadGrades();
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Помилка при оновленні в базі.");
            }
        } catch (NumberFormatException e) {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Помилка: Введіть ціле число!");
        }
    }

    // --- НОВЕ: ДОПОМІЖНИЙ МЕТОД ДЛЯ ОЧИЩЕННЯ ПОЛІВ ---
    private void clearFields() {
        studentField.clear();
        studentField.setDisable(false); // Розблоковуємо поле студента
        gradeField.clear();
        if (controlTypeField != null) controlTypeField.clear();
        gradeTable.getSelectionModel().clearSelection(); // Знімаємо виділення з таблиці
    }

    @FXML
    void handleDeleteSelectedGrade(javafx.event.ActionEvent event) {
        Grade selected = gradeTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            gradeDAO.deleteGrade(selected.getId());
            loadGrades();
            clearFields(); // Очищаємо поля після видалення
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Запис видалено.");
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Оберіть рядок для видалення!");
        }
    }

    @FXML
    void handleLogout(javafx.event.ActionEvent event) {
        try {
            com.gradebook.main.App.changeScene("/com/gradebook/view/LoginView.fxml", "Авторизація");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}