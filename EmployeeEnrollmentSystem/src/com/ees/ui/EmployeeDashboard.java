package com.ees.ui;
 
import com.ees.dao.UserDAO;
import com.ees.model.UserModel;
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
 
/**
 * EmployeeDashboard
 * Used by BOTH HR and Employee roles.
 * HR sees extra menus: Enroll Employee, All Employees, Verify Documents.
 * Employee only sees: My Profile, Leave Requests, Attendance, My Salary Slip, Notifications.
 */
public class EmployeeDashboard {
 
    private Stage stage;
    private StackPane content;
    private Button activeBtn = null;
 
    public void show(Stage stage) {
        this.stage = stage;
        String role = SessionManager.getInstance().getRole();
        stage.setTitle(role + " Dashboard - EES");
        stage.setMaximized(true);
        stage.setMinWidth(960);
        stage.setMinHeight(620);
 
        BorderPane root = new BorderPane();
        root.setStyle(StyleManager.mainBg());
        root.setLeft(buildSidebar(role));
        root.setTop(buildTopBar(role));
 
        content = new StackPane();
        content.setPadding(new Insets(20));
        content.setStyle(StyleManager.mainBg());
        content.getChildren().add(buildProfile());
        root.setCenter(content);
 
        stage.setScene(new Scene(root));
        stage.show();
    }
 
    // ---- SIDEBAR ----
    private VBox buildSidebar(String role) {
        VBox sb = new VBox(4);
        sb.setPrefWidth(220);
        sb.setPadding(new Insets(24, 12, 24, 12));
        sb.setStyle("-fx-background-color: " + StyleManager.COLOR_PRIMARY + ";");
 
        Label brand = new Label("EES  |  " + role);
        brand.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        brand.setStyle("-fx-text-fill: white; -fx-padding: 0 0 20 6;");
        sb.getChildren().add(brand);
 
        // HR gets extra management menus; Employee does not
        String[] menus;
        if ("HR".equals(role)) {
            menus = new String[]{
                "My Profile",
                "Enroll Employee",
                "All Employees",
                "Verify Documents",
                "Leave Requests",
                "Attendance",
                "My Salary Slip",
                "Notifications"
            };
        } else {
            menus = new String[]{
                "My Profile",
                "Leave Requests",
                "Attendance",
                "My Salary Slip",
                "Notifications"
            };
        }
 
        for (String m : menus) {
            Button btn = sidebarButton(m);
            btn.setOnAction(e -> handleNav(m, btn));
            sb.getChildren().add(btn);
        }
 
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sb.getChildren().add(spacer);
 
        Button logout = new Button("  Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setStyle(StyleManager.dangerBtn() + "-fx-background-color: #7F1D1D;");
        logout.setOnAction(e -> {
            SessionManager.getInstance().logout();
            stage.close();
            new LoginScreen().show(new Stage());
        });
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
    private HBox buildTopBar(String role) {
        HBox bar = new HBox();
        bar.setPadding(new Insets(14, 24, 14, 24));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-width: 0 0 1 0;");
 
        Label title = new Label(role + " Dashboard");
        title.setStyle(StyleManager.pageTitle());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
 
        String name = SessionManager.getInstance().getCurrentUser().getFullName();
        Label user = new Label(role + ":  " + name);
        user.setStyle("-fx-font-size: 13px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
        bar.getChildren().addAll(title, spacer, user);
        return bar;
    }
 
    // ---- MY PROFILE ----
    private ScrollPane buildProfile() {
        UserModel me = SessionManager.getInstance().getCurrentUser();
        boolean isAdmin = "Admin".equals(me.getRole());
 
        VBox card = new VBox(14);
        card.setStyle(StyleManager.card());
        card.setMaxWidth(540);
 
        Label heading = new Label("My Profile");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(10);
 
        // Read-only fields
        TextField tfId    = roField(String.valueOf(me.getUserId()));
        TextField tfName  = roField(me.getFullName());
        TextField tfEmail = roField(me.getEmail());
        TextField tfRole  = roField(me.getRole());
        TextField tfDept  = roField(safe(me.getDepartment()));
        TextField tfPos   = roField(safe(me.getPosition()));
 
        // Editable fields
        TextField tfPhone = edField(safe(me.getPhone()));
        TextField tfAddr  = edField(safe(me.getAddress()));
 
        Label statusBadge = new Label(me.getStatus());
        statusBadge.setStyle(StyleManager.statusBadge(me.getStatus()));
 
        addRow(grid, 0, "Employee ID:",   tfId);
        addRow(grid, 1, "Full Name:",     tfName);
        addRow(grid, 2, "Email:",         tfEmail);
        addRow(grid, 3, "Phone:",         tfPhone);
        addRow(grid, 4, "Address:",       tfAddr);
        addRow(grid, 5, "Role:",          tfRole);
        addRow(grid, 6, "Department:",    tfDept);
        addRow(grid, 7, "Position:",      tfPos);
        addRow(grid, 8, "Status:",        statusBadge);
 
        // Salary row only for non-Admin
        if (!isAdmin) {
            TextField tfSalary = roField(me.getSalaryDisplay());
            tfSalary.setStyle(StyleManager.inputField() +
                "-fx-background-color: #F0FDF4; -fx-border-color: #86EFAC; -fx-font-weight: bold;");
            addRow(grid, 9, "Monthly Salary:", tfSalary);
        }
 
        Label msgLbl = new Label("");
        msgLbl.setStyle("-fx-font-size: 12px;");
 
        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle(StyleManager.primaryBtn());
        saveBtn.setOnAction(e -> {
            try {
                me.setPhone(tfPhone.getText().trim());
                me.setAddress(tfAddr.getText().trim());
                new UserDAO().update(me);
                msgLbl.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                msgLbl.setText("Profile updated successfully.");
            } catch (Exception ex) {
                msgLbl.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                msgLbl.setText("Error: " + ex.getMessage());
            }
        });
 
        card.getChildren().addAll(heading, grid, saveBtn, msgLbl);
 
        VBox wrap = new VBox(card);
        wrap.setPadding(new Insets(10));
        ScrollPane sp = new ScrollPane(wrap);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }
 
    // ---- NAV ----
    private void handleNav(String menu, Button btn) {
        if (activeBtn != null) activeBtn.setStyle(StyleManager.sidebarBtn());
        activeBtn = btn;
        btn.setStyle(StyleManager.sidebarBtnActive());
 
        switch (menu) {
            case "My Profile":       content.getChildren().setAll(buildProfile());                      break;
            case "Enroll Employee":  content.getChildren().setAll(new EnrollEmployeeScreen().getPane()); break;
            case "All Employees":    content.getChildren().setAll(new AllEmployeesScreen().getPane());   break;
            case "Verify Documents": content.getChildren().setAll(new DocumentVerificationScreen().getPane()); break;
            case "Leave Requests":   content.getChildren().setAll(new LeaveManagementScreen().getPane()); break;
            case "Attendance":       content.getChildren().setAll(new AttendanceScreen().getPane());     break;
            case "My Salary Slip":   content.getChildren().setAll(new SalarySlipScreen().getPane());    break;
            case "Notifications":    content.getChildren().setAll(new NotificationScreen().getPane());  break;
        }
    }
 
    // ---- Helpers ----
    private TextField roField(String val) {
        TextField tf = new TextField(val == null ? "" : val);
        tf.setEditable(false);
        tf.setStyle(StyleManager.inputField() + "-fx-background-color: #F3F4F6;");
        return tf;
    }
 
    private TextField edField(String val) {
        TextField tf = new TextField(val == null ? "" : val);
        tf.setStyle(StyleManager.inputField());
        return tf;
    }
 
    private void addRow(GridPane g, int row, String label, javafx.scene.Node field) {
        Label l = new Label(label);
        l.setStyle(StyleManager.labelNormal());
        l.setPrefWidth(150);
        g.add(l, 0, row);
        g.add(field, 1, row);
    }
 
    private String safe(String s) { return s == null ? "" : s; }
}