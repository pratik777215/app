package com.ees.ui;
 
import com.ees.dao.NotificationDAO;
import com.ees.model.NotificationModel;
import com.ees.util.SessionManager;
import com.ees.util.StyleManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
 
import java.util.List;
 
public class NotificationScreen {
 
    public Region getPane() {
        VBox pane = new VBox(14);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("Notifications");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        int userId = SessionManager.getInstance().getCurrentUser().getUserId();
 
        ListView<NotificationModel> list = new ListView<>();
        list.setPrefHeight(450);
        VBox.setVgrow(list, Priority.ALWAYS);
 
        list.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(NotificationModel n, boolean empty) {
                super.updateItem(n, empty);
                if (empty || n == null) { setText(null); setGraphic(null); return; }
                VBox cell = new VBox(4);
                cell.setPadding(new Insets(8));
 
                Label titleLbl = new Label((n.isRead() ? "" : "  ") + n.getTitle());
                titleLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
                titleLbl.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
                Label msgLbl = new Label(n.getMessage());
                msgLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
                msgLbl.setWrapText(true);
 
                if (n.getCreatedAt() != null) {
                    Label timeLbl = new Label(n.getCreatedAt().toLocalDate().toString());
                    timeLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #9CA3AF;");
                    cell.getChildren().addAll(titleLbl, msgLbl, timeLbl);
                } else {
                    cell.getChildren().addAll(titleLbl, msgLbl);
                }
 
                setGraphic(cell); setText(null);
                if (!n.isRead()) {
                    setStyle("-fx-background-color: #EFF6FF; -fx-border-color: #BFDBFE;" +
                             "-fx-border-width: 0 0 0 4;");
                } else {
                    setStyle("");
                }
            }
        });
 
        Label msgLabel = new Label("");
        msgLabel.setStyle("-fx-font-size: 12px;");
 
        Button markAllBtn = new Button("Mark All as Read");
        markAllBtn.setStyle(StyleManager.outlineBtn());
 
        // Load notifications
        try {
            List<NotificationModel> notifs = new NotificationDAO().getByUserId(userId);
            list.getItems().setAll(notifs);
            long unread = notifs.stream().filter(n -> !n.isRead()).count();
            if (unread > 0) {
                msgLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_ACCENT + ";");
                msgLabel.setText("You have " + unread + " unread notification(s).");
            } else {
                msgLabel.setText("All notifications read.");
            }
        } catch (Exception e) { msgLabel.setText("Error: " + e.getMessage()); }
 
        markAllBtn.setOnAction(e -> {
            try {
                new NotificationDAO().markAllAsRead(userId);
                list.getItems().forEach(n -> n.setRead(true));
                list.refresh();
                msgLabel.setStyle("-fx-font-size: 12px;");
                msgLabel.setText("All notifications marked as read.");
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        pane.getChildren().addAll(heading, markAllBtn, list, msgLabel);
        return pane;
    }
}