package com.ees.ui;
 
import com.ees.dao.DocumentDAO;
import com.ees.dao.NotificationDAO;
import com.ees.dao.UserDAO;
import com.ees.model.DocumentModel;
import com.ees.model.UserModel;
import com.ees.util.StyleManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
 
import java.awt.Desktop;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
 
public class DocumentVerificationScreen {
 
    private UserModel currentEmployee;
    private ListView<DocumentModel> docList = new ListView<>();
    private Label statusLabel = new Label("");
    private Label empStatusBadge = new Label("—");
 
    public Region getPane() {
        VBox pane = new VBox(16);
        pane.setPadding(new Insets(10, 16, 16, 10));
 
        Label heading = new Label("Document Verification");
        heading.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        heading.setStyle("-fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
 
        // ---- Search row ----
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Employee ID or Email");
        searchField.setStyle(StyleManager.inputField() + "-fx-pref-width: 260;");
        Button searchBtn = new Button("Search");
        searchBtn.setStyle(StyleManager.primaryBtn());
        searchRow.getChildren().addAll(new Label("Find Employee:"), searchField, searchBtn);
 
        // ---- Employee detail card ----
        VBox detailCard = new VBox(10);
        detailCard.setStyle(StyleManager.card());
        detailCard.setMaxWidth(560);
        detailCard.setVisible(false); detailCard.setManaged(false);
 
        Label empIdVal   = infoVal("—");
        Label empNameVal = infoVal("—");
        Label empEmailVal= infoVal("—");
 
        GridPane detailGrid = new GridPane();
        detailGrid.setHgap(16); detailGrid.setVgap(8);
        detailGrid.add(infoKey("Employee ID:"), 0,0); detailGrid.add(empIdVal,    1,0);
        detailGrid.add(infoKey("Name:"),        0,1); detailGrid.add(empNameVal,  1,1);
        detailGrid.add(infoKey("Email:"),       0,2); detailGrid.add(empEmailVal, 1,2);
        detailGrid.add(infoKey("Status:"),      0,3); detailGrid.add(empStatusBadge, 1,3);
        detailCard.getChildren().add(detailGrid);
 
        // ---- Upload card ----
        VBox uploadCard = new VBox(12);
        uploadCard.setStyle(StyleManager.card() + "-fx-background-color: #F0FDF4;");
        uploadCard.setMaxWidth(560);
        uploadCard.setVisible(false); uploadCard.setManaged(false);
 
        Label uploadTitle = new Label("Upload Document");
        uploadTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        uploadTitle.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
 
        ComboBox<String> docTypeBox = new ComboBox<>();
        docTypeBox.getItems().addAll("Citizenship", "Passport", "Driving License",
                                     "Degree Certificate", "SSF Card", "Other");
        docTypeBox.setPromptText("Select Document Type");
        docTypeBox.setStyle(StyleManager.inputField());
 
        TextField filePathField = new TextField();
        filePathField.setEditable(false);
        filePathField.setPromptText("No file selected");
        filePathField.setStyle(StyleManager.inputField() + "-fx-pref-width: 260;");
 
        final File[] selectedFile = {null};
        Button browseBtn = new Button("Browse");
        browseBtn.setStyle(StyleManager.outlineBtn());
        Button uploadBtn = new Button("Upload Document");
        uploadBtn.setStyle(StyleManager.primaryBtn());
 
        HBox fileRow = new HBox(10);
        fileRow.setAlignment(Pos.CENTER_LEFT);
        fileRow.getChildren().addAll(filePathField, browseBtn, uploadBtn);
 
        uploadCard.getChildren().addAll(uploadTitle, docTypeBox, fileRow);
 
        // ---- Documents list card ----
        VBox docsCard = new VBox(12);
        docsCard.setStyle(StyleManager.card());
        docsCard.setMaxWidth(560);
        docsCard.setVisible(false); docsCard.setManaged(false);
 
        Label docsTitle = new Label("Employee Documents");
        docsTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
 
        docList.setPrefHeight(180);
        docList.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(DocumentModel d, boolean empty) {
                super.updateItem(d, empty);
                if (empty || d == null) { setText(null); return; }
                setText(d.toString());
            }
        });
 
        HBox docBtnRow = new HBox(10);
        Button viewDocBtn   = new Button("View Document");
        viewDocBtn.setStyle(StyleManager.outlineBtn());
        Button verifyDocBtn = new Button("Mark Verified");
        verifyDocBtn.setStyle(StyleManager.primaryBtn());
        Button verifyEmpBtn = new Button("Verify Employee");
        verifyEmpBtn.setStyle("-fx-background-color: " + StyleManager.COLOR_SUCCESS +
                              "; -fx-text-fill: white; -fx-font-weight: bold;" +
                              "-fx-padding: 10 20; -fx-background-radius: 6; -fx-cursor: hand;");
        docBtnRow.getChildren().addAll(viewDocBtn, verifyDocBtn, verifyEmpBtn);
 
        docsCard.getChildren().addAll(docsTitle, docList, docBtnRow);
        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-font-size: 12px;");
 
        // ---- ACTIONS ----
        searchBtn.setOnAction(e -> {
            String q = searchField.getText().trim();
            if (q.isEmpty()) { statusLabel.setText("Enter Employee ID or Email."); return; }
            try {
                UserDAO dao = new UserDAO();
                currentEmployee = q.matches("\\d+") ?
                    dao.findById(Integer.parseInt(q)) : dao.findByEmail(q);
 
                if (currentEmployee == null) {
                    statusLabel.setText("Employee not found.");
                    detailCard.setVisible(false); detailCard.setManaged(false);
                    uploadCard.setVisible(false); uploadCard.setManaged(false);
                    docsCard.setVisible(false);   docsCard.setManaged(false);
                    return;
                }
                empIdVal.setText(String.valueOf(currentEmployee.getUserId()));
                empNameVal.setText(currentEmployee.getFullName());
                empEmailVal.setText(currentEmployee.getEmail());
                empStatusBadge.setStyle(StyleManager.statusBadge(currentEmployee.getStatus()));
                empStatusBadge.setText(currentEmployee.getStatus());
 
                detailCard.setVisible(true); detailCard.setManaged(true);
                uploadCard.setVisible(true); uploadCard.setManaged(true);
                docsCard.setVisible(true);   docsCard.setManaged(true);
                refreshDocs();
                statusLabel.setText("");
            } catch (Exception ex) { statusLabel.setText("Error: " + ex.getMessage()); }
        });
 
        browseBtn.setOnAction(e -> {
            if (currentEmployee == null) return;
            FileChooser fc = new FileChooser();
            fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PDF / Images", "*.pdf","*.png","*.jpg","*.jpeg"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
            );
            selectedFile[0] = fc.showOpenDialog(browseBtn.getScene().getWindow());
            if (selectedFile[0] != null) filePathField.setText(selectedFile[0].getAbsolutePath());
        });
 
        uploadBtn.setOnAction(e -> {
            if (currentEmployee == null) { statusLabel.setText("Search for an employee first."); return; }
            if (selectedFile[0] == null) { statusLabel.setText("Select a file."); return; }
            if (docTypeBox.getValue() == null) { statusLabel.setText("Select document type."); return; }
            try {
                String dir = "documents/" + currentEmployee.getUserId();
                Files.createDirectories(Paths.get(dir));
                String destName = docTypeBox.getValue().replace(" ","_").toLowerCase()
                                  + "_" + System.currentTimeMillis() + "_" + selectedFile[0].getName();
                Path dest = Paths.get(dir, destName);
                Files.copy(selectedFile[0].toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
 
                DocumentModel doc = new DocumentModel(
                    currentEmployee.getUserId(), docTypeBox.getValue(),
                    selectedFile[0].getName(), dest.toString(), LocalDate.now()
                );
                new DocumentDAO().insert(doc);
                statusLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                statusLabel.setText("Document uploaded.");
                filePathField.clear(); selectedFile[0] = null; docTypeBox.setValue(null);
                refreshDocs();
            } catch (Exception ex) { statusLabel.setText("Upload error: " + ex.getMessage()); }
        });
 
        viewDocBtn.setOnAction(e -> {
            DocumentModel sel = docList.getSelectionModel().getSelectedItem();
            if (sel == null) { statusLabel.setText("Select a document."); return; }
            try {
                File f = new File(sel.getFilePath());
                if (f.exists()) Desktop.getDesktop().open(f);
                else statusLabel.setText("File not found: " + sel.getFilePath());
            } catch (Exception ex) { statusLabel.setText("Cannot open: " + ex.getMessage()); }
        });
 
        verifyDocBtn.setOnAction(e -> {
            DocumentModel sel = docList.getSelectionModel().getSelectedItem();
            if (sel == null) { statusLabel.setText("Select a document."); return; }
            try {
                new DocumentDAO().setVerified(sel.getDocId(), true);
                statusLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                statusLabel.setText("Document marked as verified.");
                refreshDocs();
            } catch (Exception ex) { statusLabel.setText("Error: " + ex.getMessage()); }
        });
 
        verifyEmpBtn.setOnAction(e -> {
            if (currentEmployee == null) return;
            if (docList.getItems().isEmpty()) { statusLabel.setText("No documents uploaded yet."); return; }
            if ("Verified".equals(currentEmployee.getStatus())) { statusLabel.setText("Already verified."); return; }
            try {
                new UserDAO().updateStatus(currentEmployee.getUserId(), "Verified");
                currentEmployee.setStatus("Verified");
                empStatusBadge.setStyle(StyleManager.statusBadge("Verified"));
                empStatusBadge.setText("Verified");
                NotificationDAO.send(currentEmployee.getUserId(),
                    "Account Verified",
                    "Your account and documents have been verified. You can now log in.");
                statusLabel.setStyle("-fx-text-fill: " + StyleManager.COLOR_SUCCESS + ";");
                statusLabel.setText("Employee verified and notified.");
            } catch (Exception ex) { statusLabel.setText("Error: " + ex.getMessage()); }
        });
 
        pane.getChildren().addAll(heading, searchRow, detailCard, uploadCard, docsCard, statusLabel);
 
        ScrollPane scroll = new ScrollPane(pane);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scroll;
    }
 
    private void refreshDocs() {
        if (currentEmployee == null) return;
        try {
            List<DocumentModel> docs = new DocumentDAO().getByUserId(currentEmployee.getUserId());
            docList.getItems().setAll(docs);
        } catch (Exception e) { statusLabel.setText("Error loading docs: " + e.getMessage()); }
    }
 
    private Label infoKey(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " + StyleManager.COLOR_TEXT_GREY + ";");
        return l;
    }
 
    private Label infoVal(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size: 13px; -fx-text-fill: " + StyleManager.COLOR_TEXT_DARK + ";");
        return l;
    }
}