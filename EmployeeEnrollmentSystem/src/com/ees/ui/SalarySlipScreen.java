package com.ees.ui;
 
import com.ees.dao.SalaryDAO;
import com.ees.dao.UserDAO;
import com.ees.model.SalarySlipModel;
import com.ees.model.UserModel;
import com.ees.util.SessionManager;
import com.ees.util.StyleManager;
import javafx.beans.property.SimpleStringProperty;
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
 
public class SalarySlipScreen {
 
    public Region getPane() {
        VBox pane = new VBox(16);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("Salary & Payroll");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        boolean isAdmin = SessionManager.getInstance().isAdmin();
 
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: transparent;");
 
        if (!isAdmin) {
            tabs.getTabs().add(new Tab("My Salary Slip",       buildMySlipTab()));
            tabs.getTabs().add(new Tab("Deduction History",    buildDeductionTab()));
        }
        if (isAdmin) {
            tabs.getTabs().add(new Tab("Generate Slip",        buildGenerateTab()));
            tabs.getTabs().add(new Tab("Monthly Payroll",      buildPayrollTab()));
        }
 
        pane.getChildren().addAll(heading, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return pane;
    }
 
    // ---- Employee: view own salary slip ----
    private ScrollPane buildMySlipTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(16));
 
        UserModel me = SessionManager.getInstance().getCurrentUser();
 
        HBox monthRow = new HBox(10);
        monthRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> monthBox = monthComboBox();
        monthBox.setStyle(StyleManager.inputField() + "-fx-pref-width: 140;");
        Button loadBtn = new Button("Load Slip");
        loadBtn.setStyle(StyleManager.primaryBtn());
        monthRow.getChildren().addAll(new Label("Month:"), monthBox, loadBtn);
 
        VBox slipCard = new VBox();
        slipCard.setStyle(StyleManager.card());
        slipCard.setMaxWidth(580);
        slipCard.setVisible(false); slipCard.setManaged(false);
 
        Label placeholder = new Label("Select a month and click Load Slip.");
        placeholder.setStyle("-fx-font-size: 13px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
 
        Label msgLabel = new Label("");
        msgLabel.setStyle("-fx-font-size: 12px;");
 
        loadBtn.setOnAction(e -> {
            try {
                SalarySlipModel slip = new SalaryDAO().getSlip(me.getUserId(), monthBox.getValue());
                if (slip == null) {
                    msgLabel.setText("No slip generated yet for this month. Ask Admin to generate it.");
                    slipCard.setVisible(false); slipCard.setManaged(false);
                    placeholder.setVisible(true); placeholder.setManaged(true);
                } else {
                    fillSlipCard(slipCard, slip);
                    slipCard.setVisible(true); slipCard.setManaged(true);
                    placeholder.setVisible(false); placeholder.setManaged(false);
                    msgLabel.setText("");
                }
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        vbox.getChildren().addAll(monthRow, placeholder, slipCard, msgLabel);
        ScrollPane sp = new ScrollPane(vbox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }
 
    // ---- Employee: deduction history ----
    private VBox buildDeductionTab() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
 
        Label title = new Label("Leave Deduction History");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
 
        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
 
        table.getColumns().addAll(
            strCol("Month",          0, 100),
            strCol("Days Deducted",  1, 110),
            strCol("Amount",         2, 140),
            strCol("Reason",         3, 240)
        );
 
        Label msgLabel = new Label("");
        msgLabel.setStyle("-fx-font-size: 12px;");
 
        try {
            int uid = SessionManager.getInstance().getCurrentUser().getUserId();
            List<String[]> rows = new SalaryDAO().getDeductionHistory(uid);
            table.getItems().setAll(rows);
            msgLabel.setText(rows.isEmpty() ? "No deductions recorded yet." : rows.size() + " record(s).");
        } catch (Exception e) { msgLabel.setText("Error: " + e.getMessage()); }
 
        vbox.getChildren().addAll(title, table, msgLabel);
        return vbox;
    }
 
    // ---- Admin: generate slip for an employee ----
    private ScrollPane buildGenerateTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(16));
 
        Label title = new Label("Generate Monthly Salary Slip");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
 
        VBox infoCard = new VBox(6);
        infoCard.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 8; -fx-padding: 12;");
        Label info = new Label(
            "Net Salary = Base Salary  -  Leave Deductions  -  Absence Deductions\n" +
            "Leave deductions are recorded automatically when you approve leave requests.\n" +
            "Absent days (from attendance records) are also deducted at the daily rate (Salary / 26).");
        info.setStyle("-fx-font-size: 12px; -fx-text-fill: #1E40AF;");
        info.setWrapText(true);
        infoCard.getChildren().add(info);
 
        VBox card = new VBox(14);
        card.setStyle(StyleManager.card());
        card.setMaxWidth(620);
 
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Employee ID or email");
        searchField.setStyle(StyleManager.inputField() + "-fx-pref-width: 220;");
        Button searchBtn = new Button("Find");
        searchBtn.setStyle(StyleManager.primaryBtn());
        searchRow.getChildren().addAll(new Label("Employee:"), searchField, searchBtn);
 
        TextField tfName   = roField(); TextField tfSalary = roField();
        GridPane empGrid = new GridPane(); empGrid.setHgap(12); empGrid.setVgap(8);
        empGrid.add(fLbl("Name:"),        0,0); empGrid.add(tfName,   1,0);
        empGrid.add(fLbl("Base Salary:"), 0,1); empGrid.add(tfSalary, 1,1);
 
        ComboBox<String> monthBox = monthComboBox();
        monthBox.setStyle(StyleManager.inputField() + "-fx-pref-width: 140;");
        GridPane monthGrid = new GridPane(); monthGrid.setHgap(12); monthGrid.setVgap(8);
        monthGrid.add(fLbl("Month:"), 0,0); monthGrid.add(monthBox, 1,0);
 
        Button generateBtn = new Button("Generate Salary Slip");
        generateBtn.setStyle(StyleManager.primaryBtn());
        generateBtn.setDisable(true);
 
        Label genMsg = new Label("");
        genMsg.setStyle("-fx-font-size: 12px;");
 
        VBox resultCard = new VBox();
        resultCard.setStyle(StyleManager.card() + "-fx-background-color: #F0FDF4;");
        resultCard.setMaxWidth(580);
        resultCard.setVisible(false); resultCard.setManaged(false);
 
        UserModel[] selUser = {null};
 
        searchBtn.setOnAction(e -> {
            String q = searchField.getText().trim();
            try {
                UserDAO dao = new UserDAO();
                UserModel u = q.matches("\\d+") ? dao.findById(Integer.parseInt(q)) : dao.findByEmail(q);
                if (u == null || "Admin".equals(u.getRole())) {
                    genMsg.setText(u == null ? "Not found." : "Admin has no salary slip.");
                    selUser[0] = null; generateBtn.setDisable(true); return;
                }
                selUser[0] = u;
                tfName.setText(u.getFullName());
                tfSalary.setText(u.getSalaryDisplay());
                generateBtn.setDisable(false); genMsg.setText("");
            } catch (Exception ex) { genMsg.setText("Error: " + ex.getMessage()); }
        });
 
        generateBtn.setOnAction(e -> {
            if (selUser[0] == null) return;
            try {
                SalarySlipModel slip = new SalaryDAO().generateSlip(selUser[0], monthBox.getValue());
                fillSlipCard(resultCard, slip);
                resultCard.setVisible(true); resultCard.setManaged(true);
                genMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                genMsg.setText("Slip generated for " + selUser[0].getFullName());
            } catch (Exception ex) { genMsg.setText("Error: " + ex.getMessage()); }
        });
 
        card.getChildren().addAll(searchRow, empGrid, monthGrid, generateBtn, genMsg);
        vbox.getChildren().addAll(title, infoCard, card, resultCard);
        ScrollPane sp = new ScrollPane(vbox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }
 
    // ---- Admin: monthly payroll overview ----
    private VBox buildPayrollTab() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
 
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> monthBox = monthComboBox();
        monthBox.setStyle(StyleManager.inputField() + "-fx-pref-width: 140;");
        Button loadBtn = new Button("Load Payroll");
        loadBtn.setStyle(StyleManager.primaryBtn());
        filterRow.getChildren().addAll(new Label("Month:"), monthBox, loadBtn);
 
        TableView<SalarySlipModel> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
 
        TableColumn<SalarySlipModel, String> colPct = new TableColumn<>("Attend %");
        colPct.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getAttendancePercent() + "%"));
        colPct.setPrefWidth(75);
 
        table.getColumns().addAll(
            slipCol("Employee",   "employeeName",      160),
            slipCol("Department", "employeeDepartment",110),
            slipCol("Present",    "daysPresent",        70),
            slipCol("Absent",     "daysAbsent",         70),
            colPct,
            slipCol("Base (Rs.)", "baseSalary",        120),
            slipCol("Deduct",     "totalDeduction",    110),
            slipCol("Net (Rs.)",  "netSalary",         120)
        );
 
        Label msgLabel  = new Label("");
        Label totalLabel = new Label("");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
 
        loadBtn.setOnAction(e -> {
            try {
                List<SalarySlipModel> list = new SalaryDAO().getAllSlipsForMonth(monthBox.getValue());
                table.getItems().setAll(list);
                double total = list.stream().mapToDouble(SalarySlipModel::getNetSalary).sum();
                totalLabel.setText(String.format("Total Net Payroll — %s :   Rs. %,.2f",
                    monthBox.getValue(), total));
                msgLabel.setText("Showing " + list.size() + " slip(s).");
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        vbox.getChildren().addAll(filterRow, table, totalLabel, msgLabel);
        return vbox;
    }
 
    // ---- Fill slip card ----
    private void fillSlipCard(VBox card, SalarySlipModel slip) {
        card.getChildren().clear();
        card.setPadding(new Insets(24));
        card.setSpacing(14);
 
        // Header
        VBox header = new VBox(4);
        header.setAlignment(Pos.CENTER);
        Label org = new Label("Employee Enrollment System  —  University of Bedfordshire");
        org.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        Label slipTitle = new Label("SALARY SLIP  |  " + slip.getSlipMonth());
        slipTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        header.getChildren().addAll(org, slipTitle);
 
        Separator sep1 = new Separator();
 
        // Employee info
        GridPane empGrid = new GridPane(); empGrid.setHgap(24); empGrid.setVgap(8);
        empGrid.add(kv("Name:",       slip.getEmployeeName()),       0,0);
        empGrid.add(kv("Department:", slip.getEmployeeDepartment()), 1,0);
        empGrid.add(kv("Position:",   slip.getEmployeePosition()),   0,1);
        empGrid.add(kv("Month:",      slip.getSlipMonth()),          1,1);
 
        Separator sep2 = new Separator();
 
        // Attendance summary
        Label attTitle = new Label("Attendance Summary");
        attTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
 
        HBox attRow = new HBox(16);
        attRow.getChildren().addAll(
            attBadge("Working Days",  String.valueOf(slip.getWorkingDays()), StyleManager.COLOR_TEXT_GREY),
            attBadge("Days Present",  String.valueOf(slip.getDaysPresent()),  StyleManager.COLOR_SUCCESS),
            attBadge("Days Absent",   String.valueOf(slip.getDaysAbsent()),   StyleManager.COLOR_ACCENT2),
            attBadge("Attendance %",  slip.getAttendancePercent() + "%",      StyleManager.COLOR_ACCENT)
        );
 
        Separator sep3 = new Separator();
 
        // Salary breakdown
        Label salTitle = new Label("Salary Breakdown");
        salTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
 
        GridPane salGrid = new GridPane(); salGrid.setHgap(50); salGrid.setVgap(10);
        salGrid.add(salRow("Base Salary",     String.format("Rs. %,.2f", slip.getBaseSalary())),     0,0);
        salGrid.add(salRow("Total Deduction", String.format("- Rs. %,.2f", slip.getTotalDeduction())),0,1);
 
        Separator sep4 = new Separator();
 
        HBox netRow = new HBox();
        netRow.setAlignment(Pos.CENTER_RIGHT);
        Label netLbl = new Label("NET SALARY");
        netLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        Label netVal = new Label(String.format("Rs. %,.2f", slip.getNetSalary()));
        netVal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        netVal.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        netRow.getChildren().addAll(netLbl, spacer, netVal);
 
        card.getChildren().addAll(header, sep1, empGrid, sep2, attTitle, attRow, sep3, salTitle, salGrid, sep4, netRow);
    }
 
    // ---- Helpers ----
    private HBox kv(String key, String val) {
        HBox b = new HBox(6);
        Label k = new Label(key); k.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        Label v = new Label(val == null ? "—" : val); v.setStyle("-fx-font-size: 13px;");
        b.getChildren().addAll(k, v); return b;
    }
 
    private VBox salRow(String label, String val) {
        VBox b = new VBox(2);
        Label l = new Label(label); l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        Label v = new Label(val);   v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        b.getChildren().addAll(l, v); return b;
    }
 
    private VBox attBadge(String label, String val, String color) {
        VBox b = new VBox(4); b.setAlignment(Pos.CENTER);
        b.setStyle("-fx-background-color: " + color + "22; -fx-background-radius: 8; -fx-padding: 10 18;");
        Label v = new Label(val); v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        v.setStyle("-fx-text-fill: " + color + ";");
        Label l = new Label(label); l.setStyle("-fx-font-size: 11px; -fx-text-fill: " + color + ";");
        b.getChildren().addAll(v, l); return b;
    }
 
    private ComboBox<String> monthComboBox() {
        ComboBox<String> box = new ComboBox<>();
        LocalDate now = LocalDate.now();
        for (int i = 0; i < 12; i++)
            box.getItems().add(now.minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM")));
        box.setValue(now.format(DateTimeFormatter.ofPattern("yyyy-MM")));
        return box;
    }
 
    private TextField roField() {
        TextField tf = new TextField(); tf.setEditable(false);
        tf.setStyle(StyleManager.inputField() + "-fx-background-color: #F3F4F6;"); return tf;
    }
 
    private Label fLbl(String t) {
        Label l = new Label(t); l.setStyle(StyleManager.labelNormal()); l.setPrefWidth(120); return l;
    }
 
    @SuppressWarnings("unchecked")
    private <T> TableColumn<String[], T> strCol(String title, int idx, int w) {
        TableColumn<String[], T> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> (javafx.beans.value.ObservableValue<T>)
            new SimpleStringProperty(cell.getValue()[idx]));
        c.setPrefWidth(w); return c;
    }
 
    @SuppressWarnings("unchecked")
    private <T> TableColumn<SalarySlipModel, T> slipCol(String title, String prop, int w) {
        TableColumn<SalarySlipModel, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }
}