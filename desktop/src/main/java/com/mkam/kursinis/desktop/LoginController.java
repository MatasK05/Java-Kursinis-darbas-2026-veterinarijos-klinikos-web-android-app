package com.mkam.kursinis.desktop;

import com.mkam.kursinis.db.Database;
import com.mkam.kursinis.db.DbErrors;
import com.mkam.kursinis.model.Admin;
import com.mkam.kursinis.model.Manager;
import com.mkam.kursinis.model.User;
import com.mkam.kursinis.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label statusLabel;
    private final AuthService auth = new AuthService();

    @FXML
    private void login() {
        statusLabel.setText("");
        try {
            //connect on first login, settings come from database.properties
            if (!Database.isConnected()) Database.connect();
            User user = auth.login(usernameField.getText(), passwordField.getText());
            if (!(user instanceof Admin) && !(user instanceof Manager)) {
                statusLabel.setText("Darbalaukio programa skirta administratoriams ir įmonių vadovams. "
                        + "Savininkai ir prižiūrėtojai naudoja Android programėlę.");
                return;
            }
            Session.setUser(user);
            MainApplication.showMain();
        } catch (Exception error) {
            if (DbErrors.isConnectionFailure(error)) Database.disconnect();
            statusLabel.setText(DbErrors.message(error));
            passwordField.clear();
        }
    }
}
