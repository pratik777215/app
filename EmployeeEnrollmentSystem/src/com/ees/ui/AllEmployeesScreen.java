package com.ees.ui;
 
import com.ees.dao.UserDAO;
import com.ees.model.UserModel;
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
 
import java.util.List;
 
public class AllEmployeesScreen {
 
    private TableView<UserModel> table;
    private ObservableList<UserModel> data = FXCollections.observableArrayList();
 
    public Region getPane() {
        VBox pane = new VBox(16);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("All Employees");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        // Search bar
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Search by name or email...");
        searchField.setStyle(StyleManager.inputField() + "-fx-pref-width: 300;");
        Button searchBtn  = new Button("Search");
        searchBtn.setStyle(StyleManager.primaryBtn());
        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle(StyleManager.outlineBtn());
        Button editBtn    = new Button("Edit Selected");
        editBtn.setStyle(StyleManager.primaryBtn());
        Button deleteBtn  = new Button("Delete Selected");
        deleteBtn.setStyle(StyleManager.dangerBtn());
        searchRow.getChildren().addAll(searchField, searchBtn, showAllBtn, editBtn, deleteBtn);
 
        // Table
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
        VBox.setVgrow(table, Priority.ALWAYS);
 
        table.getColumns().addAll(
            col("ID",         "userId",     60),
            col("Full Name",  "fullName",  160),
            col("Email",      "email",     200),
            col("Role",       "role",       80),
            col("Department", "department",120),
            col("Position",   "position",  130),
            col("Salary",     "salaryDisplay", 120),
            statusCol()
        );
        table.setItems(data);
 
        Label msgLabel = new Label("");
        msgLabel.setStyle("-fx-font-size: 12px;");
 
        // Load all on open
        loadAll(msgLabel);
 
        searchBtn.setOnAction(e -> {
            String kw = searchField.getText().trim();
            if (kw.isEmpty()) { loadAll(msgLabel); return; }
            try {
                List<UserModel> res = new UserDAO().search(kw);
                data.setAll(res);
                msgLabel.setText("Found " + res.size() + " result(s).");
            } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
        });
 
        showAllBtn.setOnAction(e -> { searchField.clear(); loadAll(msgLabel); });
 
        deleteBtn.setOnAction(e -> {
            UserModel sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { msgLabel.setText("Select an employee first."); return; }
            if ("Admin".equals(sel.getRole())) { msgLabel.setText("Cannot delete Admin account."); return; }
 
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + sel.getFullName() + "? This cannot be undone.",
                ButtonType.YES, ButtonType.NO);
            confirm.setHeaderText(null);
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    try {
                        new UserDAO().delete(sel.getUserId());
                        data.remove(sel);
                        msgLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                        msgLabel.setText("Employee deleted.");
                    } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
                }
            });
        });
 
        editBtn.setOnAction(e -> {
            UserModel sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { msgLabel.setText("Select an employee to edit."); return; }
            openEditDialog(sel, msgLabel);
        });
 
        pane.getChildren().addAll(heading, searchRow, table, msgLabel);
        return pane;
    }
 
    private void loadAll(Label msgLabel) {
        try {
            List<UserModel> list = new UserDAO().getAll();
            data.setAll(list);
            msgLabel.setText("Showing " + list.size() + " employee(s).");
        } catch (Exception e) { msgLabel.setText("Error: " + e.getMessage()); }
    }
 
    private void openEditDialog(UserModel u, Label msgLabel) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Edit: " + u.getFullName());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
 
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(16));
 
        TextField tfPhone  = tf(u.getPhone());
        TextField tfAddr   = tf(u.getAddress());
        TextField tfPos    = tf(u.getPosition());
 
        ComboBox<String> cbDept = new ComboBox<>();
        cbDept.getItems().addAll("IT","HR","Finance","Marketing","Operations");
        cbDept.setValue(u.getDepartment());
 
        // Roles: Admin, HR, Employee (no Manager)
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("Employee","HR","Admin");
        cbRole.setValue(u.getRole());
 
        ComboBox<String> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll("Pending","Verified","Rejected","Inactive");
        cbStatus.setValue(u.getStatus());
 
        TextField tfSalary = tf("Admin".equals(u.getRole()) ? "0" : String.valueOf(u.getSalary()));
        tfSalary.setDisable("Admin".equals(u.getRole()));
 
        cbRole.valueProperty().addListener((obs, old, nv) ->
            tfSalary.setDisable("Admin".equals(nv)));
 
        grid.add(lbl("Phone:"),       0,0); grid.add(tfPhone,  1,0);
        grid.add(lbl("Address:"),     0,1); grid.add(tfAddr,   1,1);
        grid.add(lbl("Position:"),    0,2); grid.add(tfPos,    1,2);
        grid.add(lbl("Department:"),  0,3); grid.add(cbDept,   1,3);
        grid.add(lbl("Role:"),        0,4); grid.add(cbRole,   1,4);
        grid.add(lbl("Status:"),      0,5); grid.add(cbStatus, 1,5);
        grid.add(lbl("Salary (Rs.):"),0,6); grid.add(tfSalary, 1,6);
 
        dlg.getDialogPane().setContent(grid);
        dlg.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                u.setPhone(tfPhone.getText());
                u.setAddress(tfAddr.getText());
                u.setPosition(tfPos.getText());
                u.setDepartment(cbDept.getValue());
                u.setRole(cbRole.getValue());
                u.setStatus(cbStatus.getValue());
                if (!"Admin".equals(cbRole.getValue())) {
                    try { u.setSalary(Double.parseDouble(tfSalary.getText())); }
                    catch (NumberFormatException ignored) {}
                }
                try {
                    new UserDAO().update(u);
                    table.refresh();
                    msgLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                    msgLabel.setText("Employee updated.");
                } catch (Exception ex) { msgLabel.setText("Error: " + ex.getMessage()); }
            }
        });
    }
 
    private TableColumn<UserModel, String> statusCol() {
        TableColumn<UserModel, String> c = new TableColumn<>("Status");
        c.setCellValueFactory(new PropertyValueFactory<>("status"));
        c.setPrefWidth(90);
        c.setCellFactory(tc -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setGraphic(null); return; }
                Label badge = new Label(s);
                badge.setStyle(StyleManager.statusBadge(s));
                setGraphic(badge); setText(null);
            }
        });
        return c;
    }
 
    @SuppressWarnings("unchecked")
    private <T> TableColumn<UserModel, T> col(String title, String prop, int w) {
        TableColumn<UserModel, T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        return c;
    }
 
    private TextField tf(String v) {
        TextField t = new TextField(v == null ? "" : v);
        t.setStyle(StyleManager.inputField());
        return t;
    }
 
    private Label lbl(String t) {
        Label l = new Label(t); l.setStyle(StyleManager.labelNormal()); l.setPrefWidth(120); return l;
    }
}