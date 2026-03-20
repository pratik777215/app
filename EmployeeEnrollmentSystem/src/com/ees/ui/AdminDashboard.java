package com.ees.ui;
 
import com.ees.dao.LeaveRequestDAO;
import com.ees.dao.UserDAO;
import com.ees.util.SessionManager;
import com.ees.util.StyleManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
 
public class AdminDashboard {
 
    private Stage stage;
    private StackPane content;
    private Button activeBtn = null;
 
    public void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("Admin Dashboard - EES");
        stage.setMaximized(true);
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
 
        BorderPane root = new BorderPane();
        root.setStyle(StyleManager.mainBg());
        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());
 
        content = new StackPane();
        content.setPadding(new Insets(20));
        content.setStyle(StyleManager.mainBg());
        content.getChildren().add(buildOverview());
        root.setCenter(content);
 
        stage.setScene(new Scene(root));
        stage.show();
    }
 
    // ---- SIDEBAR ----
    private VBox buildSidebar() {
        VBox sb = new VBox(4);
        sb.setPrefWidth(225);
        sb.setPadding(new Insets(24, 12, 24, 12));
        sb.setStyle("-fx-background-color: " + StyleManager.COLOR_PRIMARY + ";");
 
        Label brand = new Label("EES  |  Admin");
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        brand.setStyle("-fx-text-fill: white; -fx-padding: 0 0 20 6;");
        sb.getChildren().add(brand);
 
        String[][] menus = {
            {"Overview"},
            {"Enroll Employee"},
            {"All Employees"},
            {"Verify Documents"},
            {"Leave Requests"},
            {"Attendance"},
            {"Salary & Payroll"},
            {"Notifications"}
        };
 
        for (String[] m : menus) {
            Button btn = sidebarButton(m[0]);
            btn.setOnAction(e -> handleNav(m[0], btn));
            sb.getChildren().add(btn);
        }
 
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sb.getChildren().add(spacer);
 
        Button logout = new Button("  Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setStyle(StyleManager.dangerBtn() + "-fx-background-color: #7F1D1D;");
        logout.setOnAction(e -> logout());
        sb.getChildren().add(logout);
        return sb;
    }
 
    private Button sidebarButton(String text) {
        Button b = new Button("  " + text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle(StyleManager.sidebarBtn());
        b.setOnMouseEntered(e -> { if (b != activeBtn) b.setStyle(StyleManager.sidebarBtnActive()); });
        b.setOnMouseExited(e  -> { if (b != activeBtn) b.setStyle(StyleManager.sidebarBtn()); });
        return b;
    }
 
    // ---- TOP BAR ----
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(14, 24, 14, 24));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");
 
        Label title = new Label("Admin Dashboard");
        title.setStyle(StyleManager.pageTitle());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
 
        String name = SessionManager.getInstance().getCurrentUser().getFullName();
        Label user = new Label("Admin:  " + name);
        user.setStyle("-fx-font-size: 13px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
        bar.getChildren().addAll(title, spacer, user);
        return bar;
    }
 
    // ---- OVERVIEW ----
    private VBox buildOverview() {
        VBox pane = new VBox(24);
        pane.setPadding(new Insets(4));
 
        Label heading = new Label("System Overview");
        heading.setStyle(StyleManager.sectionLabel());
 
        HBox statsRow = new HBox(16);
        try {
            UserDAO dao = new UserDAO();
            int total    = dao.countAll();
            int verified = dao.countByStatus("Verified");
            int pending  = dao.countByStatus("Pending");
            int leaves   = 0;
            try { leaves = new LeaveRequestDAO().getPending().size(); } catch (Exception ignored) {}
 
            statsRow.getChildren().addAll(
                statCard("Total Employees", String.valueOf(total),    StyleManager.COLOR_PRIMARY),
                statCard("Verified",        String.valueOf(verified), StyleManager.COLOR_SUCCESS),
                statCard("Pending",         String.valueOf(pending),  StyleManager.COLOR_WARNING),
                statCard("Pending Leaves",  String.valueOf(leaves),   "#7C3AED")
            );
        } catch (Exception e) {
            statsRow.getChildren().add(new Label("Could not load stats: " + e.getMessage()));
        }
 
        Label quickLabel = new Label("Quick Actions");
        quickLabel.setStyle(StyleManager.sectionLabel());
 
        HBox actions = new HBox(12);
        actions.getChildren().addAll(
            quickBtn("Enroll Employee",  () -> load(new EnrollEmployeeScreen().getPane())),
            quickBtn("All Employees",    () -> load(new AllEmployeesScreen().getPane())),
            quickBtn("Verify Documents", () -> load(new DocumentVerificationScreen().getPane())),
            quickBtn("Leave Requests",   () -> load(new LeaveManagementScreen().getPane()))
        );
 
        pane.getChildren().addAll(heading, statsRow, quickLabel, actions);
        return pane;
    }
 
    private VBox statCard(String label, String value, String color) {
        VBox c = new VBox(6);
        c.setAlignment(Pos.CENTER);
        c.setPadding(new Insets(20));
        c.setPrefWidth(170);
        c.setPrefHeight(100);
        c.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 12;");
 
        Label val = new Label(value);
        val.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        val.setStyle("-fx-text-fill: white;");
 
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255,255,255,0.8);");
 
        c.getChildren().addAll(val, lbl);
        return c;
    }
 
    private Button quickBtn(String text, Runnable action) {
        Button b = new Button(text);
        b.setStyle(StyleManager.primaryBtn());
        b.setOnAction(e -> action.run());
        return b;
    }
 
    // ---- NAV ----
    private void handleNav(String menu, Button btn) {
        if (activeBtn != null) activeBtn.setStyle(StyleManager.sidebarBtn());
        activeBtn = btn;
        btn.setStyle(StyleManager.sidebarBtnActive());
 
        switch (menu) {
            case "Overview":         content.getChildren().setAll(buildOverview());                     break;
            case "Enroll Employee":  load(new EnrollEmployeeScreen().getPane());                        break;
            case "All Employees":    load(new AllEmployeesScreen().getPane());                          break;
            case "Verify Documents": load(new DocumentVerificationScreen().getPane());                  break;
            case "Leave Requests":   load(new LeaveManagementScreen().getPane());                       break;
            case "Attendance":       load(new AttendanceScreen().getPane());                            break;
            case "Salary & Payroll": load(new SalarySlipScreen().getPane());                           break;
            case "Notifications":    load(new NotificationScreen().getPane());                          break;
        }
    }
 
    private void load(Region pane) {
        content.getChildren().setAll(pane);
    }
 
    private void logout() {
        SessionManager.getInstance().logout();
        stage.close();
        new LoginScreen().show(new Stage());
    }
}