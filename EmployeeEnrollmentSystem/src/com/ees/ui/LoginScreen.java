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
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
 
public class LoginScreen {
 
    private Stage stage;
 
    public void show(Stage stage) {
        this.stage = stage;
        stage.setTitle("EES - Employee Enrollment System");
        stage.setMaximized(true);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
 
        HBox root = new HBox();
        root.setStyle("-fx-background-color: " + StyleManager.COLOR_PRIMARY + ";");
 
        StackPane left = buildLeft();
        HBox.setHgrow(left, Priority.ALWAYS);
 
        VBox right = buildRight();
        right.setPrefWidth(480);
        right.setMinWidth(420);
        right.setMaxWidth(540);
 
        root.getChildren().addAll(left, right);
        stage.setScene(new Scene(root));
        stage.show();
    }
 
    // ---- LEFT PANEL ----
    private StackPane buildLeft() {
        StackPane stack = new StackPane();
 
        Rectangle bg = new Rectangle();
        bg.widthProperty().bind(stack.widthProperty());
        bg.heightProperty().bind(stack.heightProperty());
        bg.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0.0, Color.web("#0D1B2A")),
            new Stop(0.5, Color.web("#1B3A4B")),
            new Stop(1.0, Color.web("#0F3460"))));
 
        Circle b1 = new Circle(160, Color.web("#00BFA5", 0.06));
        StackPane.setAlignment(b1, Pos.TOP_LEFT);
        StackPane.setMargin(b1, new Insets(-60, 0, 0, -60));
 
        Circle b2 = new Circle(100, Color.web("#00BFA5", 0.04));
        StackPane.setAlignment(b2, Pos.BOTTOM_LEFT);
        StackPane.setMargin(b2, new Insets(0, 0, 60, 120));
 
        Circle b3 = new Circle(80, Color.web("#FF6F61", 0.05));
        StackPane.setAlignment(b3, Pos.CENTER_RIGHT);
        StackPane.setMargin(b3, new Insets(80, 60, 0, 0));
 
        VBox content = new VBox(28);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(60, 50, 60, 60));
        content.setMaxWidth(520);
 
        // Logo
        StackPane logo = new StackPane();
        Circle logoBg = new Circle(38, Color.web("#00BFA5", 0.15));
        logoBg.setStroke(Color.web("#00BFA5", 0.4));
        logoBg.setStrokeWidth(1.5);
        Label logoTxt = new Label("EES");
        logoTxt.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        logoTxt.setStyle("-fx-text-fill: #00BFA5;");
        logo.getChildren().addAll(logoBg, logoTxt);
        logo.setMaxWidth(80);
 
        // Brand
        VBox brand = new VBox(6);
        Label title = new Label("Employee Enrollment");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);
        Label sub = new Label("System");
        sub.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        sub.setStyle("-fx-text-fill: #00BFA5;");
        brand.getChildren().addAll(title, sub);
 
        // Divider
        Region div = new Region();
        div.setPrefHeight(2); div.setMaxWidth(60);
        div.setStyle("-fx-background-color: #00BFA5; -fx-background-radius: 2;");
 
        // Feature cards
        VBox cards = new VBox(12);
        cards.getChildren().addAll(
            featureCard("#00BFA5", "SECURE ACCESS",
                "Role-based login for Admin, HR and Employee"),
            featureCard("#FF6F61", "LEAVE MANAGEMENT",
                "Apply, approve leave with automatic salary deduction"),
            featureCard("#7C3AED", "PAYROLL & ATTENDANCE",
                "Track attendance percentage and generate salary slips")
        );
 
        Label footer = new Label("University of Bedfordshire  |  CIS096-1  |  Group 60");
        footer.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");
 
        content.getChildren().addAll(logo, brand, div, cards, footer);
        stack.getChildren().addAll(bg, b1, b2, b3, content);
        return stack;
    }
 
    private VBox featureCard(String accent, String title, String desc) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(13, 16, 13, 16));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.04);" +
                      "-fx-border-color: " + accent + "44;" +
                      "-fx-border-radius: 10; -fx-background-radius: 10;");
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");
        Label d = new Label(desc);
        d.setStyle("-fx-font-size: 12px; -fx-text-fill: #94A3B8;");
        d.setWrapText(true);
        card.getChildren().addAll(t, d);
        return card;
    }
 
    // ---- RIGHT PANEL ----
    private VBox buildRight() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: white;");
        panel.setPadding(new Insets(0, 52, 0, 52));
 
        VBox form = new VBox(0);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setMaxWidth(360);
 
        Label heading = new Label("Welcome Back");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        Label subH = new Label("Sign in to continue");
        subH.setStyle("-fx-font-size: 13px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        VBox.setMargin(subH, new Insets(4, 0, 32, 0));
 
        // Email
        Label emailLbl = fieldLabel("Email Address");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(44);
        emailField.setStyle(inputNormal());
        emailField.focusedProperty().addListener((o, ov, nv) ->
            emailField.setStyle(nv ? inputFocused() : inputNormal()));
        VBox.setMargin(emailField, new Insets(6, 0, 18, 0));
 
        // Password
        Label passLbl = fieldLabel("Password");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.setPrefHeight(44);
        passField.setStyle(inputNormal());
        passField.focusedProperty().addListener((o, ov, nv) ->
            passField.setStyle(nv ? inputFocused() : inputNormal()));
        VBox.setMargin(passField, new Insets(6, 0, 18, 0));
 
        // Role
        Label roleLbl = fieldLabel("Login As");
        ComboBox<String> roleBox = new ComboBox<>();
        // Roles: Admin, HR, Employee (Manager removed)
        roleBox.getItems().addAll("Admin", "HR", "Employee");
        roleBox.setPromptText("Select your role");
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.setPrefHeight(44);
        roleBox.setStyle(inputNormal());
        VBox.setMargin(roleBox, new Insets(6, 0, 24, 0));
 
        // Error label
        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_ACCENT2 +
                          "; -fx-padding: 8 12; -fx-background-color: #FFF1F0;" +
                          "-fx-background-radius: 6; -fx-border-color: #FFCDC9; -fx-border-radius: 6;");
        errorLbl.setVisible(false);
        errorLbl.setManaged(false);
        errorLbl.setWrapText(true);
        VBox.setMargin(errorLbl, new Insets(0, 0, 14, 0));
 
        // Sign In button
        Button loginBtn = new Button("Sign In  \u2192");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(46);
        loginBtn.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        loginBtn.setStyle("-fx-background-color: " + StyleManager.COLOR_PRIMARY +
                          "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
            "-fx-background-color: " + StyleManager.COLOR_SECONDARY +
            "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
            "-fx-background-color: " + StyleManager.COLOR_PRIMARY +
            "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"));
        VBox.setMargin(loginBtn, new Insets(0, 0, 10, 0));
 
        // Clear button
        Button clearBtn = new Button("Clear");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setPrefHeight(42);
        clearBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " +
                          StyleManager.COLOR_TEXT_GREY + "; -fx-border-color: #E5E7EB;" +
                          "-fx-border-radius: 8; -fx-cursor: hand; -fx-font-size: 13px;");
 
        // Bottom note
        HBox bottomRow = new HBox(10);
        bottomRow.setAlignment(Pos.CENTER);
        VBox.setMargin(bottomRow, new Insets(18, 0, 0, 0));
        Region d1 = new Region(); d1.setPrefHeight(1);
        d1.setStyle("-fx-background-color: #F3F4F6;"); HBox.setHgrow(d1, Priority.ALWAYS);
        Region d2 = new Region(); d2.setPrefHeight(1);
        d2.setStyle("-fx-background-color: #F3F4F6;"); HBox.setHgrow(d2, Priority.ALWAYS);
        Label note = new Label("secured with role-based access");
        note.setStyle("-fx-font-size: 11px; -fx-text-fill: #D1D5DB;");
        bottomRow.getChildren().addAll(d1, note, d2);
 
        // ---- LOGIN ACTION ----
        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pass  = passField.getText();
            String role  = roleBox.getValue();
 
            if (email.isEmpty() || pass.isEmpty() || role == null) {
                showError(errorLbl, "\u26A0  Please fill in all fields."); return;
            }
            try {
                UserDAO dao = new UserDAO();
                UserModel user = dao.authenticate(email, pass);
                if (user == null) {
                    showError(errorLbl, "\u2717  Invalid email or password."); return;
                }
                if (!user.getRole().equals(role)) {
                    showError(errorLbl, "\u2717  This account is not registered as '" + role + "'."); return;
                }
                if (!"Verified".equals(user.getStatus()) && !"Admin".equals(user.getRole())) {
                    showError(errorLbl, "\u2717  Account not verified yet. Contact Admin."); return;
                }
                SessionManager.getInstance().setCurrentUser(user);
                hideError(errorLbl);
                navigate(user.getRole());
            } catch (Exception ex) {
                showError(errorLbl, "\u2717  Error: " + ex.getMessage());
            }
        });
 
        clearBtn.setOnAction(e -> {
            emailField.clear(); passField.clear(); roleBox.setValue(null); hideError(errorLbl);
        });
 
        passField.setOnAction(e  -> loginBtn.fire());
        emailField.setOnAction(e -> passField.requestFocus());
 
        form.getChildren().addAll(heading, subH,
            emailLbl, emailField, passLbl, passField, roleLbl, roleBox,
            errorLbl, loginBtn, clearBtn, bottomRow);
 
        panel.getChildren().add(form);
        return panel;
    }
 
    private void navigate(String role) {
        Stage s = new Stage();
        switch (role) {
            case "Admin": new AdminDashboard().show(s);    break;
            case "HR":    new EmployeeDashboard().show(s); break;
            default:      new EmployeeDashboard().show(s); break;
        }
        stage.close();
    }
 
    private void showError(Label l, String msg) { l.setText(msg); l.setVisible(true); l.setManaged(true); }
    private void hideError(Label l)             { l.setVisible(false); l.setManaged(false); }
 
    private Label fieldLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #374151;");
        return l;
    }
 
    private String inputNormal() {
        return "-fx-background-color: #F9FAFB; -fx-border-color: #E5E7EB;" +
               "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0 12; -fx-font-size: 13px;";
    }
 
    private String inputFocused() {
        return "-fx-background-color: #F9FAFB; -fx-border-color: " + StyleManager.COLOR_ACCENT + ";" +
               "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 0 12; -fx-font-size: 13px;";
    }
}