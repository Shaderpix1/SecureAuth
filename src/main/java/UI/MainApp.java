package UI;

import atlantafx.base.theme.PrimerDark;
import database.DatabaseManager;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.User;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        DatabaseManager.initDatabase();

        TabPane authTabs = new TabPane();
        authTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        authTabs.getTabs().addAll(
                createPasswordTab(stage),
                createPasskeyTab(stage),
                createFaceIdTab(stage)
        );

        VBox root = new VBox(16);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("SecureAuth Login");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        root.getChildren().addAll(title, authTabs);

        stage.setTitle("SecureAuth");
        stage.setScene(new Scene(root, 420, 340));
        stage.show();
    }

    private Tab createPasswordTab(Stage stage) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Benutzername");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Passwort");

        Label statusLabel = new Label();
        Button loginBtn = new Button("Mit Passwort anmelden");
        loginBtn.setDefaultButton(true);

        loginBtn.setOnAction(e -> {
            User user = DatabaseManager.loginUser(
                    usernameField.getText().trim(),
                    passwordField.getText()
            );
            handleLoginResult(stage, user, statusLabel);
            passwordField.clear();
        });

        VBox box = new VBox(10, usernameField, passwordField, loginBtn, statusLabel);
        box.setPadding(new Insets(16));
        return new Tab("Passwort", box);
    }

    private Tab createPasskeyTab(Stage stage) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Benutzername");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Passkey-PIN");

        Label statusLabel = new Label();
        Button loginBtn = new Button("Passkey bestätigen");

        loginBtn.setOnAction(e -> {
            User user = DatabaseManager.loginWithPasskey(
                    usernameField.getText().trim(),
                    pinField.getText().trim()
            );
            handleLoginResult(stage, user, statusLabel);
            pinField.clear();
        });

        VBox box = new VBox(10, usernameField, pinField, loginBtn, statusLabel);
        box.setPadding(new Insets(16));
        return new Tab("Passkey", box);
    }

    private Tab createFaceIdTab(Stage stage) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Benutzername");

        Label statusLabel = new Label("Bereit für Gesichtserkennung");
        Button scanBtn = new Button("Face ID scannen");

        scanBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            if (username.isEmpty() || !DatabaseManager.userExists(username)) {
                statusLabel.setText("Unbekannter Benutzer.");
                return;
            }

            scanBtn.setDisable(true);
            statusLabel.setText("Scanne Gesicht...");

            PauseTransition delay = new PauseTransition(Duration.seconds(1.2));
            delay.setOnFinished(ev -> {
                scanBtn.setDisable(false);
                // Für ein Schulprojekt kannst du hier z. B. ein faceIdEnabled-Flag prüfen
                User user = DatabaseManager.loginWithPasskey(username, "1234");
                handleLoginResult(stage, user, statusLabel);
            });
            delay.play();
        });

        VBox box = new VBox(10, usernameField, scanBtn, statusLabel);
        box.setPadding(new Insets(16));
        return new Tab("Face ID", box);
    }

    private void handleLoginResult(Stage loginStage, User user, Label statusLabel) {
        if (user == null) {
            statusLabel.setText("Anmeldung fehlgeschlagen.");
            return;
        }
        //statusLabel.setText("Angemeldet als " + user.getUsername() + " (" + user.getRole() + ")");
        // Hier zum Hauptfenster / Admin-Dashboard wechseln
        //stage.setTitle("SecureAuth – " + user.getUsername() + " [" + user.getRole() + "]");
        //loginStage.setScene(newScene);
        loginStage.close();
        new DashboardView(user).show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}
