// package thirdeye.v2;

// import java.io.IOException;
// import java.net.URL;

// import javafx.fxml.FXML;
// import javafx.fxml.FXMLLoader;
// import javafx.scene.Node;
// import javafx.scene.Scene;
// import javafx.scene.input.MouseEvent;
// import javafx.stage.Stage;

// public class MenuController {

//     @FXML
//     private void sketch(MouseEvent event) {
//         // Called when you click "Create a Sketch"
//         openScene("dashboard.fxml", event);
//     }

//     @FXML
//     private void upload(MouseEvent event) {
//         // Called when you click "Upload Sketch"
//         openScene("upload_sketch.fxml", event);
//     }

//     private void openScene(String fxmlName, MouseEvent event) {
//         try {
//             System.out.println("Loading " + fxmlName + " from classpath...");
//             URL fxmlUrl = getClass().getResource(fxmlName);
//             if (fxmlUrl == null) {
//                 System.out.println("ERROR: cannot find " + fxmlName + " next to MenuController.");
//                 return;
//             }

//             FXMLLoader loader = new FXMLLoader(fxmlUrl);
//             Scene scene = new Scene(loader.load());
//             Stage stage = new Stage();
//             stage.setTitle("New Window");
//             stage.setScene(scene);
//             stage.setResizable(false);
//             stage.show();

//             // close current window
//             ((Node) event.getSource()).getScene().getWindow().hide();

//         } catch (IOException e) {
//             e.printStackTrace();
//     }
//     }
// }


package thirdeye.v2;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MenuController {

    /**
     * Open the dashboard screen.
     * Make sure your menu.fxml buttons use onAction="#openDashboard"
     */
    @FXML
    private void openDashboard(ActionEvent event) throws IOException {
        changeScene("dashboard.fxml", event);
    }

    /**
     * Open the sketch upload / compare screen.
     * Button handler: onAction="#openUploadSketch"
     */
    @FXML
    private void openUploadSketch(ActionEvent event) throws IOException {
        changeScene("upload_sketch.fxml", event);
    }

    /**
     * Go back to login screen.
     * Button handler: onAction="#logout"
     */
    @FXML
    private void logout(ActionEvent event) throws IOException {
        changeScene("login_screen.fxml", event);
    }

    /**
     * Exit the whole application.
     * Button handler: onAction="#exitApp"
     */
    @FXML
    private void exitApp(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    /* ------------ Helper to change scenes ------------ */

    private void changeScene(String fxmlName, ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlName));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.show();
    }
}
