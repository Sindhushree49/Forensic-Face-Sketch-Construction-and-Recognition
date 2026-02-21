package thirdeye.v2;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class Upload_sketchController implements Initializable {

    @FXML private ImageView sketchImageView;
    @FXML private ImageView matchImageView;

    // CHANGE THIS PATH to the folder where your real photos live:
    // Example: C:\Users\Ravi9\OneDrive\Desktop\MINI PHOJECT SKECTHES
    private final Path datasetDir = Paths.get(
            "C:", "Users", "Ravi9", "OneDrive", "Desktop", "MINI PHOJECT SKECTHES"
    );

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("Upload_sketchController initialized. Dataset = " + datasetDir.toAbsolutePath());
    }

    @FXML
    private void onUploadSketch(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Sketch to Match");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File sketchFile = chooser.showOpenDialog(stage);
        if (sketchFile == null) return;

        sketchImageView.setImage(new Image(sketchFile.toURI().toString()));

        File best = findBestMatch(sketchFile);
        if (best != null) {
            matchImageView.setImage(new Image(best.toURI().toString()));
            System.out.println("Best match: " + best.getAbsolutePath());
        } else {
            matchImageView.setImage(null);
            System.out.println("No match found.");
        }
    }

    @FXML
    private void onClose(ActionEvent event) {
        Stage s = (Stage) ((Node) event.getSource()).getScene().getWindow();
        s.close();
    }

    // --- Matching: try name-based exact match, else pixel MSE fallback ---

    private File findBestMatch(File queryFile) {
        if (!Files.isDirectory(datasetDir)) {
            System.err.println("Dataset folder does not exist: " + datasetDir.toAbsolutePath());
            return null;
        }

        // 1) name-based
        File byName = findByFileName(queryFile);
        if (byName != null) return byName;

        // 2) pixel fallback
        return findByPixelSimilarity(queryFile);
    }

    private File findByFileName(File queryFile) {
        String sketchKey = makeKey(queryFile.getName());
        try (Stream<Path> paths = Files.walk(datasetDir)) {
            for (Path p : (Iterable<Path>) paths::iterator) {
                if (!Files.isRegularFile(p)) continue;
                String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!(name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg"))) continue;
                if (makeKey(name).equals(sketchKey)) return p.toFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private String makeKey(String filename) {
        String s = filename.toLowerCase(Locale.ROOT);
        int dot = s.lastIndexOf('.');
        if (dot > 0) s = s.substring(0, dot);
        s = s.replace("_sketch", "").replace("-sketch", "").replace(" sketch", "")
             .replace("_photo", "").replace("-photo", "").replace(" photo", "");
        return s.trim();
    }

    // pixel-based fallback (grayscale resize + MSE)
    private File findByPixelSimilarity(File queryFile) {
        final int SIZE = 150;
        BufferedImage query;
        try {
            query = ImageIO.read(queryFile);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        if (query == null) return null;
        query = toGrayscale(resize(query, SIZE, SIZE));

        double bestScore = Double.MAX_VALUE;
        File bestFile = null;

        try (Stream<Path> paths = Files.walk(datasetDir)) {
            for (Path p : (Iterable<Path>) paths::iterator) {
                if (!Files.isRegularFile(p)) continue;
                String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!(name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg"))) continue;
                try {
                    BufferedImage cand = ImageIO.read(p.toFile());
                    if (cand == null) continue;
                    cand = toGrayscale(resize(cand, SIZE, SIZE));
                    double score = computeMSE(query, cand);
                    if (score < bestScore) {
                        bestScore = score;
                        bestFile = p.toFile();
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bestFile;
    }

    private BufferedImage resize(BufferedImage img, int w, int h) {
        java.awt.Image tmp = img.getScaledInstance(w, h, java.awt.Image.SCALE_SMOOTH);
        BufferedImage resized = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resized.createGraphics();
        g.drawImage(tmp, 0, 0, null);
        g.dispose();
        return resized;
    }

    private BufferedImage toGrayscale(BufferedImage img) {
        BufferedImage gray = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g = gray.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();
        return gray;
    }

    private double computeMSE(BufferedImage a, BufferedImage b) {
        int w = a.getWidth(), h = a.getHeight();
        long sum = 0L;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int va = a.getRGB(x, y) & 0xFF;
                int vb = b.getRGB(x, y) & 0xFF;
                int d = va - vb;
                sum += d * d;
            }
        }
        return sum / (double)(w * h);
    }
}
