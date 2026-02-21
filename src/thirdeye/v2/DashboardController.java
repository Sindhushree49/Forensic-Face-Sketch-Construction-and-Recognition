package thirdeye.v2;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class DashboardController implements Initializable {

    @FXML private AnchorPane sketch;
    @FXML private FlowPane gallery;

    private final Path elementsRootBase = Paths.get(
            System.getProperty("user.dir"),
            "src", "thirdeye", "v2", "elements"
    );

    private Path elementsRoot;
    private double dragOffsetX;
    private double dragOffsetY;
    private ImageView selectedElement;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("Dashboard initialize...");
        System.out.println("elementsRootBase = " + elementsRootBase.toAbsolutePath());

        if (sketch != null) sketch.setFocusTraversable(true);

        elementsRoot = elementsRootBase;
        if (Files.isDirectory(elementsRoot)) {
            System.out.println("Using elementsRoot = " + elementsRoot.toAbsolutePath());
            try (DirectoryStream<Path> dirs = Files.newDirectoryStream(elementsRoot)) {
                for (Path p : dirs) {
                    if (Files.isDirectory(p)) {
                        System.out.println(" - " + p.getFileName());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            System.err.println("elementsRoot DOES NOT EXIST: " + elementsRoot.toAbsolutePath());
        }

        loadCategory("eyes");
    }

    /* Category buttons */
    @FXML private void showHead(ActionEvent e) { loadCategory("head"); }
    @FXML private void showHair(ActionEvent e) { loadCategory("hair"); }
    @FXML private void showEyes(ActionEvent e) { loadCategory("eyes"); }
    @FXML private void showEyebrows(ActionEvent e) { loadCategory("eyebrows"); }
    @FXML private void showNose(ActionEvent e) { loadCategory("nose"); }
    @FXML private void showLips(ActionEvent e) { loadCategory("lips"); }
    @FXML private void showMustach(ActionEvent e) { loadCategory("mustach"); }
    @FXML private void showMore(ActionEvent e) { loadCategory("more"); }

    private void loadCategory(String categoryName) {
        if (gallery == null) return;
        gallery.getChildren().clear();
        if (elementsRoot == null || !Files.isDirectory(elementsRoot)) {
            System.err.println("elementsRoot does not exist: " + elementsRoot);
            return;
        }

        String categoryLower = categoryName.toLowerCase(Locale.ROOT);
        Path categoryDir = elementsRoot.resolve(categoryName);
        if (Files.isDirectory(categoryDir)) {
            loadImagesFromDirectory(categoryDir);
        } else {
            try (Stream<Path> paths = Files.walk(elementsRoot, 5)) {
                paths.filter(Files::isRegularFile)
                     .filter(p -> {
                         String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                         boolean isImage = name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg");
                         return isImage && name.contains(categoryLower);
                     })
                     .forEach(this::addThumbnail);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void loadImagesFromDirectory(Path dir) {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path imgPath : stream) {
                String fileName = imgPath.getFileName().toString().toLowerCase(Locale.ROOT);
                if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    addThumbnail(imgPath);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void addThumbnail(Path imgPath) {
        Image thumbImage = new Image(imgPath.toUri().toString(), 100, 100, true, true);
        ImageView thumbView = new ImageView(thumbImage);
        thumbView.setFitWidth(90);
        thumbView.setFitHeight(90);
        thumbView.setPreserveRatio(true);
        thumbView.setSmooth(true);
        thumbView.setCache(true);
        thumbView.setStyle("-fx-background-color: white; -fx-border-color: #ffffff;");
        thumbView.setOnMouseClicked(e -> addElementToSketch(new Image(imgPath.toUri().toString())));
        gallery.getChildren().add(thumbView);
    }

    /* Sketch area handlers */
    private void addElementToSketch(Image image) {
        if (sketch == null) return;
        ImageView iv = new ImageView(image);
        iv.setPreserveRatio(true);
        iv.setFitWidth(180);
        iv.setSmooth(true);

        double x = (sketch.getWidth() - iv.getFitWidth()) / 2.0;
        double y = (sketch.getHeight() - iv.getFitHeight()) / 2.0;
        if (x < 0) x = 0;
        if (y < 0) y = 0;

        iv.setLayoutX(x);
        iv.setLayoutY(y);

        iv.setOnMousePressed(this::onElementMousePressed);
        iv.setOnMouseDragged(this::onElementMouseDragged);
        iv.setOnMouseClicked(this::onElementMouseClicked);
        iv.setOnScroll(this::onElementScroll);

        sketch.getChildren().add(iv);
    }

    private void onElementMousePressed(MouseEvent event) {
        Node node = (Node) event.getSource();
        dragOffsetX = event.getSceneX() - node.getLayoutX();
        dragOffsetY = event.getSceneY() - node.getLayoutY();

        if (node instanceof ImageView) {
            if (selectedElement != null) selectedElement.setStyle("");
            selectedElement = (ImageView) node;
            selectedElement.setStyle("-fx-effect: dropshadow(gaussian, gray, 10, 0.3, 0, 0);");
        }
        node.toFront();
    }

    private void onElementMouseDragged(MouseEvent event) {
        Node node = (Node) event.getSource();
        double newX = event.getSceneX() - dragOffsetX;
        double newY = event.getSceneY() - dragOffsetY;

        if (newX < 0) newX = 0;
        if (newY < 0) newY = 0;

        if (sketch != null) {
            if (newX + node.getBoundsInParent().getWidth() > sketch.getWidth())
                newX = sketch.getWidth() - node.getBoundsInParent().getWidth();
            if (newY + node.getBoundsInParent().getHeight() > sketch.getHeight())
                newY = sketch.getHeight() - node.getBoundsInParent().getHeight();
        }

        node.setLayoutX(newX);
        node.setLayoutY(newY);
    }

    private void onElementMouseClicked(MouseEvent event) {
        if (event.getButton() == MouseButton.SECONDARY) {
            Node node = (Node) event.getSource();
            sketch.getChildren().remove(node);
            if (node == selectedElement) selectedElement = null;
            event.consume();
        } else {
            sketch.requestFocus();
        }
    }

    private void onElementScroll(ScrollEvent event) {
        if (!(event.getSource() instanceof ImageView)) return;
        ImageView iv = (ImageView) event.getSource();
        double delta = event.getDeltaY();
        double factor = 1 + (delta / 400);
        double newWidth = iv.getFitWidth() * factor;
        if (newWidth < 20) newWidth = 20;
        if (newWidth > 600) newWidth = 600;
        iv.setFitWidth(newWidth);
        event.consume();
    }

    @FXML private void onSketchKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.DELETE && selectedElement != null) {
            sketch.getChildren().remove(selectedElement);
            selectedElement = null;
        }
    }

    /* Save / Reset */
    @FXML private void onSave(ActionEvent event) {
        saveImage(((Node) event.getSource()).getScene().getWindow());
    }

    private void saveImage(javafx.stage.Window owner) {
        if (sketch == null) return;
        SnapshotParameters params = new SnapshotParameters();
        Image snapshot = sketch.snapshot(params, null);
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Sketch");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        fileChooser.setInitialFileName("sketch.png");
        File file = fileChooser.showSaveDialog(owner);
        if (file != null) {
            try {
                ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", file);
                System.out.println("Saved sketch to: " + file.getAbsolutePath());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML private void onReset(ActionEvent event) {
        if (sketch != null) {
            sketch.getChildren().clear();
            selectedElement = null;
        }
    }

    /* Compare: opens the comparison window (Upload_sketchController handles matching) */
    @FXML private void onCompare(ActionEvent event) {
        System.out.println("DEBUG: onCompare() called");
        try {
            URL fxml = getClass().getResource("/thirdeye/v2/upload_sketch.fxml");
            if (fxml == null) {
                System.err.println("ERROR: Cannot find /thirdeye/v2/upload_sketch.fxml on classpath");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxml);
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Upload Sketch (Comparison)");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
