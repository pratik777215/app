package com.ees.ui;
 
import com.ees.dao.LeaveRequestDAO;
import com.ees.dao.NotificationDAO;
import com.ees.dao.SalaryDAO;
import com.ees.dao.UserDAO;
import com.ees.model.LeaveRequestModel;
import com.ees.model.UserModel;
import com.ees.util.SessionManager;
import com.ees.util.StyleManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
 
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
 
/**
 * LeaveManagementScreen
 *
 * ADMIN  : sees ALL requests, can Approve (auto salary deduction) or Reject.
 *          Admin CANNOT apply for leave.
 *
 * HR / Employee : Apply for Leave + view own requests + view approved letter.
 */
public class LeaveManagementScreen {
 
    private ObservableList<LeaveRequestModel> data = FXCollections.observableArrayList();
    private TableView<LeaveRequestModel> table;
    private Label msgLabel = new Label("");
 
    public Region getPane() {
        VBox pane = new VBox(16);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("Leave Management");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        boolean isAdmin = SessionManager.getInstance().isAdmin();
 
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: transparent;");
 
        // Tab 1: View requests
        Tab viewTab = new Tab(isAdmin ? "All Requests" : "My Requests");
        viewTab.setContent(buildViewTab(isAdmin));
        tabs.getTabs().add(viewTab);
 
        // Tab 2: Apply for leave (HR and Employee ONLY — Admin cannot apply)
        if (!isAdmin) {
            Tab applyTab = new Tab("Apply for Leave");
            applyTab.setContent(buildApplyTab());
            tabs.getTabs().add(applyTab);
        }
 
        // Tab 3: View approved letter (HR and Employee only)
        if (!isAdmin) {
            Tab letterTab = new Tab("View My Leave Letter");
            letterTab.setContent(buildViewLetterTab());
            tabs.getTabs().add(letterTab);
        }
 
        msgLabel.setWrapText(true);
        msgLabel.setStyle("-fx-font-size: 12px;");
 
        pane.getChildren().addAll(heading, tabs, msgLabel);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return pane;
    }
 
    // ---- TAB 1: View requests table ----
    private VBox buildViewTab(boolean isAdmin) {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
 
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        Button allBtn     = new Button("All");
        Button pendingBtn = new Button("Pending Only");
        allBtn.setStyle(StyleManager.primaryBtn());
        pendingBtn.setStyle(StyleManager.outlineBtn());
        filterRow.getChildren().addAll(new Label("Filter:"), allBtn, pendingBtn);
 
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
 
        table.getColumns().addAll(
            leaveCol("ID",       "leaveId",      50),
            leaveCol("Employee", "employeeName", 140),
            leaveCol("Type",     "leaveType",    100),
            leaveCol("From",     "startDate",    100),
            leaveCol("To",       "endDate",      100),
            leaveCol("Days",     "totalDays",     55),
            statusCol()
        );
        table.setItems(data);
 
        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);
 
        if (isAdmin) {
            Button approveBtn = new Button("Approve  (salary deducted automatically)");
            approveBtn.setStyle("-fx-background-color: " + StyleManager.COLOR_SUCCESS +
                                "; -fx-text-fill: white; -fx-font-weight: bold;" +
                                "-fx-padding: 9 16; -fx-background-radius: 6; -fx-cursor: hand;");
            Button rejectBtn  = new Button("Reject");
            rejectBtn.setStyle(StyleManager.dangerBtn());
 
            approveBtn.setOnAction(e -> handleApprove());
            rejectBtn.setOnAction(e  -> handleReject());
 
            Label info = new Label("Approving will automatically deduct leave days from employee salary.");
            info.setStyle("-fx-font-size: 11px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
            actionRow.getChildren().addAll(approveBtn, rejectBtn);
            vbox.getChildren().addAll(filterRow, table, actionRow, info);
        } else {
            vbox.getChildren().addAll(filterRow, table);
        }
 
        loadRequests(isAdmin);
        allBtn.setOnAction(e     -> loadRequests(isAdmin));
        pendingBtn.setOnAction(e -> {
            try { data.setAll(new LeaveRequestDAO().getPending()); }
            catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        return vbox;
    }
 
    // ---- TAB 2: Apply for leave (Employee / HR only) ----
    private VBox buildApplyTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(20));
        vbox.setMaxWidth(500);
 
        Label title = new Label("Submit Leave Application");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
 
        VBox card = new VBox(14);
        card.setStyle(StyleManager.card());
 
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Annual","Sick","Casual","Maternity","Emergency");
        typeBox.setPromptText("Select Leave Type");
        typeBox.setStyle(StyleManager.inputField());
 
        DatePicker startPicker = new DatePicker(LocalDate.now());
        DatePicker endPicker   = new DatePicker(LocalDate.now().plusDays(1));
 
        // Deduction estimate
        Label estimate = new Label("");
        estimate.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
        estimate.setWrapText(true);
 
        Runnable updateEstimate = () -> {
            try {
                LocalDate s = startPicker.getValue(), e = endPicker.getValue();
                if (s != null && e != null && e.isAfter(s)) {
                    long days  = java.time.temporal.ChronoUnit.DAYS.between(s, e) + 1;
                    double sal = SessionManager.getInstance().getCurrentUser().getSalary();
                    double ded = (sal / 26.0) * days;
                    estimate.setText(String.format(
                        "Estimated salary deduction: Rs. %,.2f  (%d day(s))", ded, days));
                } else { estimate.setText(""); }
            } catch (Exception ignored) {}
        };
        startPicker.valueProperty().addListener((o,ov,nv) -> updateEstimate.run());
        endPicker.valueProperty().addListener((o,ov,nv)   -> updateEstimate.run());
 
        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Reason for leave...");
        reasonArea.setPrefRowCount(3);
        reasonArea.setStyle("-fx-font-size: 13px; -fx-border-color: #E5E7EB; -fx-background-color: #F9FAFB;");
 
        Label applyMsg = new Label("");
        applyMsg.setWrapText(true);
 
        Button submitBtn = new Button("Submit Application");
        submitBtn.setStyle(StyleManager.primaryBtn());
 
        submitBtn.setOnAction(e -> {
            if (typeBox.getValue() == null || startPicker.getValue() == null || endPicker.getValue() == null) {
                applyMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                applyMsg.setText("Please fill all required fields."); return;
            }
            if (!endPicker.getValue().isAfter(startPicker.getValue())) {
                applyMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                applyMsg.setText("End date must be after start date."); return;
            }
            try {
                int userId = SessionManager.getInstance().getCurrentUser().getUserId();
                LeaveRequestModel lr = new LeaveRequestModel(
                    userId, typeBox.getValue(),
                    startPicker.getValue(), endPicker.getValue(), reasonArea.getText()
                );
                new LeaveRequestDAO().insert(lr);
                applyMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                applyMsg.setText("Leave application submitted. Awaiting admin approval.");
                typeBox.setValue(null); reasonArea.clear(); estimate.setText("");
            } catch (Exception ex) {
                applyMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                applyMsg.setText("Error: " + ex.getMessage());
            }
        });
 
        GridPane grid = new GridPane();
        grid.setHgap(14); grid.setVgap(10);
        grid.add(lbl("Leave Type *:"), 0,0); grid.add(typeBox,      1,0);
        grid.add(lbl("Start Date *:"), 0,1); grid.add(startPicker,  1,1);
        grid.add(lbl("End Date *:"),   0,2); grid.add(endPicker,    1,2);
        grid.add(lbl("Reason:"),       0,3); grid.add(reasonArea,   1,3);
 
        card.getChildren().addAll(grid, estimate, submitBtn, applyMsg);
        vbox.getChildren().addAll(title, card);
        return vbox;
    }
 
    // ---- TAB 3: View approved letter ----
    private VBox buildViewLetterTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(20));
 
        Label title = new Label("My Approved Leave Letter");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
 
        Label info = new Label("Enter your Leave Request ID to view the official letter.");
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
        HBox idRow = new HBox(10);
        idRow.setAlignment(Pos.CENTER_LEFT);
        TextField idField = new TextField();
        idField.setPromptText("Leave Request ID");
        idField.setStyle(StyleManager.inputField() + "-fx-pref-width: 160;");
        Button viewBtn = new Button("View Letter");
        viewBtn.setStyle(StyleManager.primaryBtn());
        idRow.getChildren().addAll(new Label("Leave ID:"), idField, viewBtn);
 
        TextArea letterView = new TextArea();
        letterView.setEditable(false);
        letterView.setPrefRowCount(16);
        letterView.setWrapText(true);
        letterView.setStyle("-fx-font-size: 13px; -fx-font-family: 'Segoe UI';" +
                            "-fx-border-color: #E5E7EB; -fx-background-color: #FAFAFA;");
        letterView.setPromptText("Your approved leave letter will appear here...");
 
        Label viewMsg = new Label("");
        viewMsg.setStyle("-fx-font-size: 12px;");
 
        viewBtn.setOnAction(e -> {
            String idStr = idField.getText().trim();
            if (idStr.isEmpty()) { viewMsg.setText("Enter a Leave ID."); return; }
            try {
                int leaveId = Integer.parseInt(idStr);
                LeaveRequestModel lr = new LeaveRequestDAO().getById(leaveId);
                int myId = SessionManager.getInstance().getCurrentUser().getUserId();
 
                if (lr == null)                  { viewMsg.setText("Not found."); return; }
                if (lr.getUserId() != myId)       { viewMsg.setText("You can only view your own letters."); return; }
                if (!"Approved".equals(lr.getStatus())) {
                    viewMsg.setText("Status: " + lr.getStatus() + " — not yet approved.");
                    letterView.clear(); return;
                }
                String letter = lr.getLeaveLetterContent();
                if (letter == null || letter.isBlank()) {
                    viewMsg.setText("Leave approved but admin has not written the letter yet.");
                    letterView.clear();
                } else {
                    letterView.setText(letter);
                    viewMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                    viewMsg.setText("Letter loaded.");
                }
            } catch (NumberFormatException ex) { viewMsg.setText("ID must be a number."); }
            catch (Exception ex)               { viewMsg.setText("Error: " + ex.getMessage()); }
        });
 
        vbox.getChildren().addAll(title, info, idRow, letterView, viewMsg);
        return vbox;
    }
 
    // ---- Approve with auto salary deduction ----
    private void handleApprove() {
        LeaveRequestModel sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { msgLabel.setText("Select a request first."); return; }
        if (!"Pending".equals(sel.getStatus())) { msgLabel.setText("Already processed."); return; }
 
        String deductInfo = "";
        try {
            UserModel emp = new UserDAO().findById(sel.getUserId());
            if (emp != null && emp.getSalary() > 0) {
                double ded = (emp.getSalary() / 26.0) * sel.getTotalDays();
                deductInfo = String.format("\n\nSalary deduction: Rs. %,.2f  (%d day(s))",
                    ded, sel.getTotalDays());
            }
        } catch (Exception ignored) {}
 
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Approve leave for " + sel.getEmployeeName() + "?" + deductInfo,
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Approve Leave"); confirm.setHeaderText(null);
 
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;
            try {
                int adminId = SessionManager.getInstance().getCurrentUser().getUserId();
 
                // Build auto letter
                String letter = buildLetter(sel);
 
                // Save approval + letter
                new LeaveRequestDAO().approveWithLetter(sel.getLeaveId(), adminId, letter);
                sel.setStatus("Approved");
                table.refresh();
 
                // Deduct salary
                UserModel emp = new UserDAO().findById(sel.getUserId());
                if (emp != null && emp.getSalary() > 0) {
                    String month = sel.getStartDate().format(DateTimeFormatter.ofPattern("yyyy-MM"));
                    new SalaryDAO().recordLeaveDeduction(
                        sel.getUserId(), sel.getLeaveId(),
                        (int) sel.getTotalDays(), emp.getSalary(), month);
                }
 
                // Notify employee
                NotificationDAO.send(sel.getUserId(), "Leave Approved",
                    "Your " + sel.getLeaveType() + " leave (" + sel.getTotalDays() +
                    " day(s)) has been approved. Salary deduction applied.");
 
                msgLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                msgLabel.setText("Leave approved, salary deducted, employee notified.");
 
            } catch (Exception ex) {
                msgLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                msgLabel.setText("Error: " + ex.getMessage());
            }
        });
    }
 
    private void handleReject() {
        LeaveRequestModel sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { msgLabel.setText("Select a request first."); return; }
        if (!"Pending".equals(sel.getStatus())) { msgLabel.setText("Already processed."); return; }
 
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Reject leave for " + sel.getEmployeeName() + "?",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Reject Leave"); confirm.setHeaderText(null);
 
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;
            try {
                new LeaveRequestDAO().reject(sel.getLeaveId(),
                    SessionManager.getInstance().getCurrentUser().getUserId());
                sel.setStatus("Rejected");
                table.refresh();
                NotificationDAO.send(sel.getUserId(), "Leave Rejected",
                    "Your " + sel.getLeaveType() + " leave request has been rejected.");
                msgLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_ACCENT2 + ";");
                msgLabel.setText("Leave rejected and employee notified.");
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
    }
 
    private String buildLetter(LeaveRequestModel lr) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String admin  = SessionManager.getInstance().getCurrentUser().getFullName();
        String today  = LocalDate.now().format(fmt);
        String from   = lr.getStartDate() == null ? "—" : lr.getStartDate().format(fmt);
        String to     = lr.getEndDate()   == null ? "—" : lr.getEndDate().format(fmt);
        String name   = lr.getEmployeeName()   == null ? "Employee"    : lr.getEmployeeName();
        String dept   = lr.getEmployeeDepartment() == null ? ""        : lr.getEmployeeDepartment();
        String pos    = lr.getEmployeePosition()   == null ? ""        : lr.getEmployeePosition();
        String first  = name.split(" ")[0];
        String applied= lr.getCreatedAt() == null ? today : lr.getCreatedAt().toLocalDate().format(fmt);
 
        return "Date: " + today + "\n\n" +
               "To,\n" + name + "\n" + pos + "\n" + dept + " Department\n\n" +
               "Subject: Approval of " + lr.getLeaveType() + " Leave\n\n" +
               "Dear " + first + ",\n\n" +
               "Your " + lr.getLeaveType().toLowerCase() + " leave application dated " + applied +
               " has been reviewed and APPROVED.\n\n" +
               "Leave Details:\n" +
               "  Leave Type  : " + lr.getLeaveType() + "\n" +
               "  From        : " + from + "\n" +
               "  To          : " + to   + "\n" +
               "  Total Days  : " + lr.getTotalDays() + " working day(s)\n" +
               "  Reason      : " + (lr.getReason() == null ? "—" : lr.getReason()) + "\n\n" +
               "Note: A salary deduction for " + lr.getTotalDays() +
               " day(s) has been applied to your salary for this month as per policy.\n\n" +
               "Please ensure proper handover of duties before proceeding on leave.\n\n" +
               "Regards,\n\n" +
               admin + "\n" +
               "System Administrator\n" +
               "Employee Enrollment System\n" +
               "University of Bedfordshire";
    }
 
    private void loadRequests(boolean isAdmin) {
        try {
            List<LeaveRequestModel> list = isAdmin ?
                new LeaveRequestDAO().getAll() :
                new LeaveRequestDAO().getByUserId(
                    SessionManager.getInstance().getCurrentUser().getUserId());
            data.setAll(list);
        } catch (Exception e) { msgLabel.setText("Error: " + e.getMessage()); }
    }
 
    private TableColumn<LeaveRequestModel, String> statusCol() {
        TableColumn<LeaveRequestModel, String> c = new TableColumn<>("Status");
        c.setCellValueFactory(new PropertyValueFactory<>("status"));
        c.setPrefWidth(90);
        c.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s);
                badge.setStyle(StyleManager.statusBadge(
                    "Approved".equals(s) ? "Verified" :
                    "Rejected".equals(s) ? "Rejected" : "Pending"));
                setGraphic(badge); setText(null);
            }
        });
        return c;
    }
 
    @SuppressWarnings("unchecked")
    private <T> TableColumn<LeaveRequestModel, T> leaveCol(String title, String prop, int w) {
        TableColumn<LeaveRequestModel, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }
 
    private Label lbl(String t) {
        Label l = new Label(t); l.setStyle(StyleManager.labelNormal()); l.setPrefWidth(110); return l;
    }
}