// 

package thirdeye.v2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;

public class ThirdEyeV2 extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        // Print working directory to debug paths
        System.out.println("Working dir = " + new File(".").getAbsolutePath());

        // Path to your first FXML screen on disk
        // Make sure login_screen.fxml is really here:
        //   C:\...\ThirdEye v2\src\thirdeye\v2\login_screen.fxml
        File fxmlFile = new File("src/thirdeye/v2/login_screen.fxml");

        if (!fxmlFile.exists()) {
            System.err.println("ERROR: FXML file not found at: " + fxmlFile.getAbsolutePath());
            throw new RuntimeException("login_screen.fxml not found");
        }

        URL fxmlUrl = fxmlFile.toURI().toURL();
        FXMLLoader loader = new FXMLLoader(fxmlUrl);

        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("ThirdEye v2");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
