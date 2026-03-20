package com.ees.ui;
 
import com.ees.dao.NotificationDAO;
import com.ees.dao.UserDAO;
import com.ees.model.UserModel;
import com.ees.util.StyleManager;
import com.ees.util.Validator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
 
public class EnrollEmployeeScreen {
 
    public Region getPane() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
 
        VBox pane = new VBox(20);
        pane.setPadding(new Insets(10, 40, 40, 10));
 
        Label heading = new Label("Enroll New Employee");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        VBox card = new VBox(14);
        card.setStyle(StyleManager.card());
        card.setMaxWidth(660);
 
        // Personal Info
        Label secPersonal = sectionLabel("Personal Information");
        TextField tfFirstName = field("Enter first name");
        TextField tfLastName  = field("Enter last name");
        TextField tfEmail     = field("Enter email address");
        TextField tfPhone     = field("10-digit phone number");
        TextField tfAddress   = field("Enter address");
        PasswordField pfPass    = passField("Set password (min 6 chars)");
        PasswordField pfConfirm = passField("Confirm password");
 
        // Employment Info
        Label secEmployment = sectionLabel("Employment Information");
        TextField tfPosition = field("e.g. Software Engineer");
 
        ComboBox<String> cbDept = new ComboBox<>();
        cbDept.getItems().addAll("IT", "HR", "Finance", "Marketing", "Operations");
        cbDept.setPromptText("Select department");
        cbDept.setStyle(StyleManager.inputField());
 
        // Roles: HR and Employee only (Admin enrolled separately / is default)
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("Employee", "HR");
        cbRole.setValue("Employee");
        cbRole.setStyle(StyleManager.inputField());
 
        // Salary section
        Label secSalary = sectionLabel("Salary Information");
 
        Label salaryNote = new Label("Admin accounts do not have a salary.");
        salaryNote.setStyle("-fx-font-size: 11px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        salaryNote.setVisible(false);
        salaryNote.setManaged(false);
 
        TextField tfSalary = field("Monthly salary in Rs. e.g. 35000");
 
        cbRole.valueProperty().addListener((obs, old, newRole) -> {
            boolean isAdmin = "Admin".equals(newRole);
            tfSalary.setVisible(!isAdmin);
            tfSalary.setManaged(!isAdmin);
            salaryNote.setVisible(isAdmin);
            salaryNote.setManaged(isAdmin);
        });
 
        Label idLabel = new Label("Employee ID: (Auto-assigned after enrollment)");
        idLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
        Label msgLabel = new Label("");
        msgLabel.setWrapText(true);
 
        // Buttons
        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        Button enrollBtn = new Button("Enroll");
        enrollBtn.setStyle(StyleManager.primaryBtn());
        Button clearBtn  = new Button("Clear");
        clearBtn.setStyle(StyleManager.outlineBtn());
        btnRow.getChildren().addAll(enrollBtn, clearBtn);
 
        // ---- ENROLL ACTION ----
        enrollBtn.setOnAction(e -> {
            String err = Validator.validateRegistration(
                tfFirstName.getText(), tfLastName.getText(),
                tfEmail.getText(), tfPhone.getText(),
                pfPass.getText(), pfConfirm.getText()
            );
            if (err != null) { msg(msgLabel, err, false); return; }
 
            if (tfPosition.getText().trim().isEmpty() || cbDept.getValue() == null) {
                msg(msgLabel, "Please fill position and department.", false); return;
            }
 
            double salary = 0.0;
            if (!"Admin".equals(cbRole.getValue())) {
                String salStr = tfSalary.getText().trim();
                if (salStr.isEmpty()) { msg(msgLabel, "Please enter salary.", false); return; }
                try {
                    salary = Double.parseDouble(salStr);
                    if (salary < 0) { msg(msgLabel, "Salary cannot be negative.", false); return; }
                } catch (NumberFormatException ex) {
                    msg(msgLabel, "Salary must be a valid number e.g. 35000", false); return;
                }
            }
 
            try {
                UserModel u = new UserModel(
                    tfFirstName.getText().trim(), tfLastName.getText().trim(),
                    tfEmail.getText().trim(),      tfPhone.getText().trim(),
                    tfAddress.getText().trim(),    pfPass.getText(),
                    cbRole.getValue(),             cbDept.getValue(),
                    tfPosition.getText().trim(),   salary
                );
 
                if (new UserDAO().insert(u)) {
                    NotificationDAO.send(u.getUserId(),
                        "Welcome to EES!",
                        "Your account has been created. Please wait for admin verification.");
 
                    idLabel.setText("Employee ID: " + u.getUserId() + " (assigned)");
                    String salInfo = "Admin".equals(u.getRole()) ? "" : "  |  Salary: " + u.getSalaryDisplay();
                    msg(msgLabel, u.getFullName() + " enrolled successfully!" + salInfo, true);
                    clearAll(tfFirstName, tfLastName, tfEmail, tfPhone, tfAddress,
                             pfPass, pfConfirm, tfPosition, cbDept, cbRole, tfSalary);
                } else {
                    msg(msgLabel, "Enrollment failed. Email may already exist.", false);
                }
            } catch (Exception ex) {
                msg(msgLabel, "Error: " + ex.getMessage(), false);
            }
        });
 
        clearBtn.setOnAction(e -> {
            clearAll(tfFirstName, tfLastName, tfEmail, tfPhone, tfAddress,
                     pfPass, pfConfirm, tfPosition, cbDept, cbRole, tfSalary);
            msgLabel.setText("");
            idLabel.setText("Employee ID: (Auto-assigned after enrollment)");
        });
 
        // Grid layout
        GridPane grid = new GridPane();
        grid.setHgap(16); grid.setVgap(12);
        row(grid, 0,  "First Name *",      tfFirstName);
        row(grid, 1,  "Last Name *",       tfLastName);
        row(grid, 2,  "Email *",           tfEmail);
        row(grid, 3,  "Phone *",           tfPhone);
        row(grid, 4,  "Address",           tfAddress);
        row(grid, 5,  "Password *",        pfPass);
        row(grid, 6,  "Confirm Password *",pfConfirm);
        row(grid, 7,  "Position *",        tfPosition);
        row(grid, 8,  "Department *",      cbDept);
        row(grid, 9,  "Role",              cbRole);
 
        GridPane salGrid = new GridPane();
        salGrid.setHgap(16); salGrid.setVgap(12);
        row(salGrid, 0, "Monthly Salary (Rs.) *", tfSalary);
 
        card.getChildren().addAll(
            secPersonal, grid,
            secEmployment,
            secSalary, salGrid, salaryNote,
            idLabel, msgLabel, btnRow
        );
 
        pane.getChildren().addAll(heading, card);
        scroll.setContent(pane);
        return scroll;
    }
 
    // ---- helpers ----
    private void row(GridPane g, int r, String lbl, javafx.scene.control.Control field) {
        Label l = new Label(lbl);
        l.setStyle(StyleManager.labelNormal());
        l.setPrefWidth(185);
        g.add(l, 0, r);
        g.add(field, 1, r);
    }
 
    private Label sectionLabel(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        l.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT + "; -fx-padding: 6 0 2 0;");
        return l;
    }
 
    private TextField field(String prompt) {
        TextField tf = new TextField(); tf.setPromptText(prompt); tf.setStyle(StyleManager.inputField()); return tf;
    }
 
    private PasswordField passField(String prompt) {
        PasswordField pf = new PasswordField(); pf.setPromptText(prompt); pf.setStyle(StyleManager.inputField()); return pf;
    }
 
    private void msg(Label l, String text, boolean ok) {
        l.setText(text);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (ok ? StyleManager.COLOR_SUCCESS : StyleManager.COLOR_ACCENT2) + ";");
    }
 
    private void clearAll(TextField fn, TextField ln, TextField em, TextField ph, TextField addr,
                          PasswordField pw, PasswordField cpw, TextField pos,
                          ComboBox<String> dept, ComboBox<String> role, TextField sal) {
        fn.clear(); ln.clear(); em.clear(); ph.clear(); addr.clear();
        pw.clear(); cpw.clear(); pos.clear(); sal.clear();
        dept.setValue(null); role.setValue("Employee");
    }
}