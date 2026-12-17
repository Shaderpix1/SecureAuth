package UI;

import database.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.User;

import java.util.List;

public class DashboardView {
    private final Stage stage;
    private final User currentUser;

    public DashboardView(User currentUser) {
        this.currentUser = currentUser;
        this.stage = new Stage();
    }
    public void show() {
        stage.setTitle("SecureAuth - Dashboard (" + currentUser.getUsername() + currentUser.getRole() + ")");
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(16));

        Label welcomeLabel = new Label(
                "Angemeldet als: " + currentUser.getUsername() + " | Rolle: " + currentUser.getRole()
        );
        welcomeLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Button logoutBtn = new Button("Abmelden");
        logoutBtn.setOnAction(e-> {
            stage.close();
            new MainApp().start(new Stage());
        });

        HBox topBar = new HBox(12, welcomeLabel, logoutBtn);
        topBar.setPadding(new Insets(0,0,14,0));
        root.setTop(topBar);

        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            root.setCenter(createAdminContent());
        } else {
            root.setCenter(createUserContent());
        }
        stage.setScene(new Scene(root, 720, 460));
        stage.show();
    }
    private VBox createAdminContent() {
        Label heading = new Label("Benutzerverwaltung (Admin)");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        TableView<User> table = new TableView<>();

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<User, String> userCol = new TableColumn<>("Benutzername");
        userCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<User, String> roleCol = new TableColumn<>("Rolle");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

        TableColumn<User, String> pinCol = new TableColumn<>("Passkey-PIN");
        pinCol.setCellValueFactory(new PropertyValueFactory<>("passkeypin"));

        table.getColumns().addAll(idCol,userCol,roleCol,pinCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        List<User> users = List.of(currentUser);
        table.setItems(FXCollections.observableArrayList(users));

        return new VBox(10, heading, table);
    }

    private VBox createUserContent() {
        Label info = new Label("Willkommen im Benutzerbereich.");

        String currentPin = currentUser.getPasskeyPin();
        boolean hasPin = currentPin != null && !currentPin.isBlank();

        Label passkeyInfo = new Label(
                hasPin
                        ? "Passkey-PIN ist hinterlegt. (" + currentUser.getPasskeyPin() + ")"
                        : "Noch keine Passkey-PIN hinterlegt."
        );

        VBox box = new VBox(10, info, passkeyInfo);

        if (!hasPin) {
            PasswordField pinField = new PasswordField();
            pinField.setPromptText("Neue Passkey-PIN eingeben");

            Label statusLabel = new Label();
            Button saveBtn = new Button("Passkey speichern");

            saveBtn.setOnAction(e -> {
                String pin = pinField.getText().trim();
                if (pin.length() < 4) {
                    statusLabel.setText("Bitte mindestens 4 Zeichen für die PIN eingeben.");
                    return;
                }

                boolean updated = DatabaseManager.updatePasskeyPin(currentUser.getId(), pin);
                pinField.clear();

                if (updated) {
                    currentUser.setPasskeyPin(pin); // optionalen Setter in User ergänzen
                    passkeyInfo.setText("Passkey-PIN ist hinterlegt.");
                    statusLabel.setText("Passkey-PIN erfolgreich gespeichert.");
                    pinField.setDisable(true);
                    saveBtn.setDisable(true);
                } else {
                    statusLabel.setText("Fehler beim Speichern der PIN.");
                }
            });

            box.getChildren().addAll(pinField, saveBtn, statusLabel);
        }

        return box;
    }
}
