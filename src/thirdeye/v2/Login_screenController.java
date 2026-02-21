// package thirdeye.v2;

// import javafx.event.ActionEvent;
// import javafx.fxml.FXML;
// import javafx.fxml.FXMLLoader;
// import javafx.fxml.Initializable;
// import javafx.scene.Node;
// import javafx.scene.Parent;
// import javafx.scene.Scene;
// import javafx.scene.control.Label;
// import javafx.scene.control.PasswordField;
// import javafx.scene.control.TextField;
// import javafx.stage.Stage;

// import java.io.File;
// import java.io.IOException;
// import java.net.URL;
// import java.util.ResourceBundle;

// public class Login_screenController implements Initializable {

//     @FXML private TextField email;
//     @FXML private PasswordField password;
//     @FXML private Label errorLabel;

//     private static final String VALID_EMAIL = "sindhugowda094@gmail.com";
//     private static final String VALID_PASS  = "Sindhu.4";

//     @Override
//     public void initialize(URL location, ResourceBundle resources) {
//         // nothing here
//     }

//     @FXML
//     private void handleSignIn(ActionEvent event) {
//         String mail = email.getText() == null ? "" : email.getText().trim();
//         String pass = password.getText() == null ? "" : password.getText().trim();

//         if (mail.isEmpty() || pass.isEmpty()) {
//             errorLabel.setText("Please enter email and password.");
//             return;
//         }

//         if (!VALID_EMAIL.equals(mail) || !VALID_PASS.equals(pass)) {
//             errorLabel.setText("Incorrect email or password.");
//             return;
//         }

//         try {
//             // AFTER LOGIN → go to menu.fxml
//             System.out.println("Loading menu.fxml from classpath...");
//             Parent root = FXMLLoader.load(getClass().getResource("/thirdeye/v2/menu.fxml"));

//             Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
//             stage.setScene(new Scene(root));
//             stage.setResizable(false);
//             stage.show();

//         } catch (IOException e) {
//             e.printStackTrace();
//             errorLabel.setText("Failed to open dashboard: " + e.getMessage());
//         }
//     }
// }

package thirdeye.v2;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class Login_screenController implements Initializable {

    @FXML private TextField email;
    @FXML private PasswordField password;
    @FXML private Label errorLabel;   // may be null if not wired in FXML

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // nothing needed
    }

    // helper: safely set error text without crashing if label is null
    private void showError(String msg) {
        System.err.println("LOGIN ERROR: " + msg);
        if (errorLabel != null) {
            errorLabel.setText(msg);
        }
    }

    @FXML
    private void handleSignIn(ActionEvent event) {
        String mail = (email != null && email.getText() != null)
                ? email.getText().trim()
                : "";
        String pass = (password != null && password.getText() != null)
                ? password.getText().trim()
                : "";

        // 1) still require something typed
        if (mail.isEmpty() || pass.isEmpty()) {
            showError("Please enter email and password.");
            return;
        }

        // 2) TEMP: accept ANY non-empty email/password, no validation
        System.out.println("Login OK (accepting any non-empty credentials). Opening dashboard.fxml...");

        try {
            // Debug: show working directory
            System.out.println("Working dir = " + new File(".").getAbsolutePath());

            // Load dashboard.fxml from filesystem
            File dashFxml = new File("src/thirdeye/v2/dashboard.fxml");
            if (!dashFxml.exists()) {
                String pathMsg = "dashboard.fxml not found at: " + dashFxml.getAbsolutePath();
                System.err.println("ERROR: " + pathMsg);
                showError(pathMsg);
                return;
            }

            URL dashUrl = dashFxml.toURI().toURL();
            Parent root = FXMLLoader.load(dashUrl);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Failed to open dashboard: " + e.getMessage());
        }
    }
}
