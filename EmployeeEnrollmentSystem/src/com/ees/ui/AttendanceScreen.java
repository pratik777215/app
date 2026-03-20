package com.ees.ui;
 
import com.ees.dao.AttendanceDAO;
import com.ees.dao.UserDAO;
import com.ees.model.AttendanceModel;
import com.ees.model.UserModel;
import com.ees.util.SessionManager;
import com.ees.util.StyleManager;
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
 
public class AttendanceScreen {
 
    public Region getPane() {
        VBox pane = new VBox(16);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("Attendance Management");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        boolean canManage = SessionManager.getInstance().canManage();
 
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color: transparent;");
 
        Tab myTab = new Tab("My Attendance");
        myTab.setContent(buildMyTab());
        tabs.getTabs().add(myTab);
 
        if (canManage) {
            Tab markTab = new Tab("Mark Attendance");
            markTab.setContent(buildMarkTab());
            tabs.getTabs().add(markTab);
 
            Tab allTab = new Tab("All Records");
            allTab.setContent(buildAllTab());
            tabs.getTabs().add(allTab);
        }
 
        pane.getChildren().addAll(heading, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return pane;
    }
 
    // ---- TAB 1: My attendance with summary cards ----
    private ScrollPane buildMyTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(16));
 
        int userId = SessionManager.getInstance().getCurrentUser().getUserId();
 
        // Month selector
        HBox monthRow = new HBox(10);
        monthRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<String> monthBox = buildMonthBox();
        monthBox.setStyle(StyleManager.inputField() + "-fx-pref-width: 140;");
        Button loadBtn = new Button("Load");
        loadBtn.setStyle(StyleManager.primaryBtn());
        monthRow.getChildren().addAll(new Label("Month:"), monthBox, loadBtn);
 
        // Summary cards
        HBox summaryRow = new HBox(14);
        VBox presentCard  = statCard("Present",      "—", StyleManager.COLOR_SUCCESS);
        VBox absentCard   = statCard("Absent",        "—", StyleManager.COLOR_ACCENT2);
        VBox lateCard     = statCard("Late",           "—", StyleManager.COLOR_WARNING);
        VBox halfdayCard  = statCard("Half-Day",       "—", "#7C3AED");
        VBox percentCard  = statCard("Attendance %",   "—%", StyleManager.COLOR_ACCENT);
        summaryRow.getChildren().addAll(presentCard, absentCard, lateCard, halfdayCard, percentCard);
 
        // Table
        TableView<AttendanceModel> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(280);
 
        TableColumn<AttendanceModel, String> colDate   = attCol("Date",   "attendanceDate", 140);
        TableColumn<AttendanceModel, String> colStatus = attCol("Status", "status",         120);
 
        colStatus.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                String color = "Present".equals(s)  ? StyleManager.COLOR_SUCCESS  :
                               "Absent".equals(s)   ? StyleManager.COLOR_ACCENT2  :
                               "Late".equals(s)     ? StyleManager.COLOR_WARNING  : "#7C3AED";
                Label badge = new Label(s);
                badge.setStyle("-fx-background-color:" + color + "; -fx-text-fill: white;" +
                               "-fx-padding: 2 10; -fx-background-radius: 10; -fx-font-size: 11px;");
                setGraphic(badge); setText(null);
            }
        });
        table.getColumns().addAll(colDate, colStatus);
 
        Label msgLabel = new Label("");
 
        Runnable doLoad = () -> {
            try {
                String month = monthBox.getValue();
                AttendanceDAO dao = new AttendanceDAO();
                List<AttendanceModel> list = dao.getByUserAndMonth(userId, month);
                table.getItems().setAll(list);
 
                int[] c = dao.countByMonth(userId, month);
                int total = c[0] + c[1] + c[2] + c[3];
                double pct = total == 0 ? 0 : Math.round((c[0] + c[2]) * 1000.0 / total) / 10.0;
 
                setCardValue(presentCard,  String.valueOf(c[0]));
                setCardValue(absentCard,   String.valueOf(c[1]));
                setCardValue(lateCard,     String.valueOf(c[2]));
                setCardValue(halfdayCard,  String.valueOf(c[3]));
                setCardValue(percentCard,  pct + "%");
                msgLabel.setText("Showing " + list.size() + " record(s) for " + month);
            } catch (Exception e) { msgLabel.setText("Error: " + e.getMessage()); }
        };
 
        loadBtn.setOnAction(e -> doLoad.run());
        doLoad.run();
 
        vbox.getChildren().addAll(monthRow, summaryRow, table, msgLabel);
        ScrollPane sp = new ScrollPane(vbox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }
 
    // ---- TAB 2: Mark attendance (Admin/HR) ----
    private ScrollPane buildMarkTab() {
        VBox vbox = new VBox(16);
        vbox.setPadding(new Insets(16));
 
        Label title = new Label("Mark Employee Attendance");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
 
        VBox card = new VBox(14);
        card.setStyle(StyleManager.card());
        card.setMaxWidth(520);
 
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Employee ID or email");
        searchField.setStyle(StyleManager.inputField() + "-fx-pref-width: 220;");
        Button searchBtn = new Button("Find");
        searchBtn.setStyle(StyleManager.primaryBtn());
        searchRow.getChildren().addAll(new Label("Employee:"), searchField, searchBtn);
 
        TextField tfName = roField(); TextField tfDept = roField();
        GridPane empGrid = new GridPane(); empGrid.setHgap(12); empGrid.setVgap(8);
        empGrid.add(fLbl("Name:"), 0,0); empGrid.add(tfName, 1,0);
        empGrid.add(fLbl("Dept:"), 0,1); empGrid.add(tfDept, 1,1);
 
        DatePicker datePicker = new DatePicker(LocalDate.now());
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Present","Absent","Late","Half-Day");
        statusBox.setValue("Present");
        statusBox.setStyle(StyleManager.inputField());
 
        GridPane markGrid = new GridPane(); markGrid.setHgap(12); markGrid.setVgap(8);
        markGrid.add(fLbl("Date:"),   0,0); markGrid.add(datePicker, 1,0);
        markGrid.add(fLbl("Status:"), 0,1); markGrid.add(statusBox,  1,1);
 
        Button markBtn = new Button("Mark Attendance");
        markBtn.setStyle(StyleManager.primaryBtn());
        markBtn.setDisable(true);
 
        Label markMsg = new Label("");
        markMsg.setStyle("-fx-font-size: 12px;");
 
        UserModel[] selUser = {null};
 
        searchBtn.setOnAction(e -> {
            String q = searchField.getText().trim();
            if (q.isEmpty()) return;
            try {
                UserDAO dao = new UserDAO();
                UserModel u = q.matches("\\d+") ? dao.findById(Integer.parseInt(q)) : dao.findByEmail(q);
                if (u == null || "Admin".equals(u.getRole())) {
                    markMsg.setText(u == null ? "Not found." : "Admin does not have attendance.");
                    selUser[0] = null; markBtn.setDisable(true); return;
                }
                selUser[0] = u;
                tfName.setText(u.getFullName());
                tfDept.setText(u.getDepartment() == null ? "—" : u.getDepartment());
                markBtn.setDisable(false); markMsg.setText("");
            } catch (Exception ex) { markMsg.setText("Error: " + ex.getMessage()); }
        });
 
        markBtn.setOnAction(e -> {
            if (selUser[0] == null) return;
            try {
                int adminId = SessionManager.getInstance().getCurrentUser().getUserId();
                new AttendanceDAO().markAttendance(new AttendanceModel(
                    selUser[0].getUserId(), datePicker.getValue(), statusBox.getValue(), adminId));
                markMsg.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                markMsg.setText("Marked: " + statusBox.getValue() + " for " +
                    selUser[0].getFullName() + " on " + datePicker.getValue());
            } catch (Exception ex) { markMsg.setText("Error: " + ex.getMessage()); }
        });
 
        card.getChildren().addAll(searchRow, empGrid, new Separator(), markGrid, markBtn, markMsg);
        vbox.getChildren().addAll(title, card);
        ScrollPane sp = new ScrollPane(vbox);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return sp;
    }
 
    // ---- TAB 3: All records by date (Admin/HR) ----
    private VBox buildAllTab() {
        VBox vbox = new VBox(12);
        vbox.setPadding(new Insets(16));
 
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button loadBtn = new Button("Load");
        loadBtn.setStyle(StyleManager.primaryBtn());
        filterRow.getChildren().addAll(new Label("Date:"), datePicker, loadBtn);
 
        TableView<AttendanceModel> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
 
        table.getColumns().addAll(
            attCol("Employee", "employeeName",   180),
            attCol("Date",     "attendanceDate", 120),
            attCol("Status",   "status",         100)
        );
 
        Label msgLabel = new Label("");
 
        loadBtn.setOnAction(e -> {
            try {
                List<AttendanceModel> list = new AttendanceDAO().getByDate(datePicker.getValue());
                table.getItems().setAll(list);
                msgLabel.setText("Showing " + list.size() + " record(s) for " + datePicker.getValue());
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        vbox.getChildren().addAll(filterRow, table, msgLabel);
        return vbox;
    }
 
    // ---- Helpers ----
    private VBox statCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(14, 20, 14, 20));
        card.setStyle("-fx-background-color:" + color + "; -fx-background-radius: 10;");
 
        Label val = new Label(value);
        val.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        val.setStyle("-fx-text-fill: white;");
        val.setId("val");
 
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: rgba(255,255,255,0.85);");
 
        card.getChildren().addAll(val, lbl);
        return card;
    }
 
    private void setCardValue(VBox card, String value) {
        card.getChildren().stream()
            .filter(n -> n instanceof Label && "val".equals(n.getId()))
            .map(n -> (Label) n)
            .findFirst()
            .ifPresent(l -> l.setText(value));
    }
 
    private ComboBox<String> buildMonthBox() {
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
        Label l = new Label(t); l.setStyle(StyleManager.labelNormal()); l.setPrefWidth(100); return l;
    }
 
    @SuppressWarnings("unchecked")
    private <T> TableColumn<AttendanceModel, T> attCol(String title, String prop, int w) {
        TableColumn<AttendanceModel, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }
}