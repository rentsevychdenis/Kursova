package com.gradebook.controller;

import com.gradebook.dao.GradeDAO;
import com.gradebook.model.Grade;
import com.gradebook.model.UserSession;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.stream.Collectors;

public class TeacherGroupsController {

   @FXML
   private VBox groupsVBox;

   @FXML
   private Label welcomeLabel;

   private GradeDAO gradeDAO = new GradeDAO();

   @FXML
   public void initialize() {
      String teacherName = UserSession.getCurrentUser().getUsername();
      String teacherSubject = UserSession.getCurrentUser().getSubject();

      if (welcomeLabel != null) {
         welcomeLabel.setText("Вітаємо, " + teacherName + "!");
      }

      loadTeacherGroups(teacherSubject);
   }

   private void loadTeacherGroups(String subject) {
      List<Grade> allGrades = gradeDAO.getAllGrades();
      List<String> groups = allGrades.stream()
              .filter(g -> subject != null && subject.equalsIgnoreCase(g.getSubject()))
              .map(Grade::getStudentGroup)
              .distinct()
              .sorted()
              .collect(Collectors.toList());

      groupsVBox.getChildren().clear();
      groupsVBox.setSpacing(15);
      groupsVBox.setAlignment(Pos.TOP_CENTER);

      if (groups.isEmpty()) {
         Label emptyLabel = new Label("У вас поки немає активних класів.");
         emptyLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 14px;");
         groupsVBox.getChildren().add(emptyLabel);
      } else {
         for (String groupName : groups) {
            groupsVBox.getChildren().add(createGroupCard(groupName, subject));
         }
      }
   }

   private VBox createGroupCard(String groupName, String subject) {
      VBox card = new VBox();
      card.getStyleClass().add("subject-card");
      card.setMaxWidth(450);
      card.setSpacing(5);

      Label titleLabel = new Label("Клас: " + groupName);
      titleLabel.getStyleClass().add("subject-title");

      Label subtitleLabel = new Label("Предмет: " + subject);
      subtitleLabel.getStyleClass().add("teacher-name");

      card.getChildren().addAll(titleLabel, subtitleLabel);

      card.setOnMouseClicked(event -> {
         UserSession.setCurrentGroup(groupName);
         openGradesPanel();
      });

      return card;
   }

   private void openGradesPanel() {
      try {
         com.gradebook.main.App.changeScene("/com/gradebook/view/TeacherView.fxml", "Клас: " + UserSession.getCurrentGroup());
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   @FXML
   void handleLogout() {
      UserSession.cleanUserSession();
      try {
         com.gradebook.main.App.changeScene("/com/gradebook/view/LoginView.fxml", "Авторизація");
      } catch (Exception e) {
         e.printStackTrace();
      }
   }
}