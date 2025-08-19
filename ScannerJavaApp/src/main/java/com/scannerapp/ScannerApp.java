package com.scannerapp;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScannerApp extends Application {
    
    private ImageView imageView;
    private Label statusLabel;
    private ScannerManager scannerManager;
    private static final String SCANNED_IMAGES_DIR = "./scanned_images/";
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestion du Scanner");
        
        // Initialisation du gestionnaire de scanner
        scannerManager = new ScannerManager();
        
        // Création du dossier pour les images scannées
        createScannedImagesDirectory();
        
        // Création de l'interface utilisateur
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        
        // Titre
        Label titleLabel = new Label("Application de Gestion de Scanner");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        // Boutons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button scanButton = new Button("Scanner un document");
        scanButton.setPrefSize(150, 40);
        scanButton.setOnAction(e -> scanDocument());
        
        Button loadButton = new Button("Charger une image");
        loadButton.setPrefSize(150, 40);
        loadButton.setOnAction(e -> loadImage());
        
        Button clearButton = new Button("Effacer");
        clearButton.setPrefSize(100, 40);
        clearButton.setOnAction(e -> clearImage());
        
        Button openFolderButton = new Button("Ouvrir dossier");
        openFolderButton.setPrefSize(120, 40);
        openFolderButton.setOnAction(e -> openScannedImagesFolder());
        
        buttonBox.getChildren().addAll(scanButton, loadButton, clearButton, openFolderButton);
        
        // Zone d'affichage de l'image
        imageView = new ImageView();
        imageView.setFitWidth(600);
        imageView.setFitHeight(400);
        imageView.setPreserveRatio(true);
        imageView.setStyle("-fx-border-color: gray; -fx-border-width: 1px;");
        
        // Label de statut
        statusLabel = new Label("Prêt à scanner");
        statusLabel.setStyle("-fx-font-size: 12px;");
        
        root.getChildren().addAll(titleLabel, buttonBox, imageView, statusLabel);
        
        Scene scene = new Scene(root, 700, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    /**
     * Crée le dossier pour les images scannées s'il n'existe pas
     */
    private void createScannedImagesDirectory() {
        try {
            Path directory = Paths.get(SCANNED_IMAGES_DIR);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
                System.out.println("Dossier créé: " + directory.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la création du dossier: " + e.getMessage());
        }
    }
    
    /**
     * Génère un nom de fichier unique avec timestamp
     */
    private String generateFileName() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return "scan_" + now.format(formatter) + ".png";
    }
    
    private void scanDocument() {
        statusLabel.setText("Lancement du scan...");
        
        new Thread(() -> {
            try {
                BufferedImage scannedImage = scannerManager.scanDocument();
                
                if (scannedImage != null) {
                    // Sauvegarde automatique de l'image
                    String fileName = generateFileName();
                    String filePath = SCANNED_IMAGES_DIR + fileName;
                    
                    boolean saved = scannerManager.saveScannedImage(scannedImage, filePath);
                    
                    Platform.runLater(() -> {
                        Image fxImage = convertToJavaFXImage(scannedImage);
                        imageView.setImage(fxImage);
                        
                        if (saved) {
                            statusLabel.setText("Document scanné et sauvegardé: " + fileName);
                            showAlert("Succès", "Image sauvegardée dans: " + filePath);
                        } else {
                            statusLabel.setText("Document scanné mais erreur de sauvegarde");
                            showAlert("Attention", "Image scannée mais erreur lors de la sauvegarde");
                        }
                    });
                } else {
                    Platform.runLater(() -> {
                        statusLabel.setText("Aucune image scannée");
                        showAlert("Scan annulé", "Le scan a été annulé ou aucun document n'a été détecté.");
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    statusLabel.setText("Erreur lors du scan");
                    showAlert("Erreur", "Erreur lors du scan: " + e.getMessage());
                });
            }
        }).start();
    }
    
    private void loadImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Sélectionner une image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        File selectedFile = fileChooser.showOpenDialog(imageView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                Image image = new Image(selectedFile.toURI().toString());
                imageView.setImage(image);
                statusLabel.setText("Image chargée: " + selectedFile.getName());
            } catch (Exception e) {
                showAlert("Erreur", "Impossible de charger l'image: " + e.getMessage());
            }
        }
    }
    
    private void clearImage() {
        imageView.setImage(null);
        statusLabel.setText("Image effacée");
    }

    private void openScannedImagesFolder() {
        try {
            File scannedImagesDir = new File(SCANNED_IMAGES_DIR);
            if (scannedImagesDir.exists() && scannedImagesDir.isDirectory()) {
                java.awt.Desktop.getDesktop().open(scannedImagesDir);
                showAlert("Dossier ouvert", "Le dossier des images scannées a été ouvert.");
            } else {
                showAlert("Dossier non trouvé", "Le dossier des images scannées n'existe pas.");
            }
        } catch (IOException e) {
            showAlert("Erreur", "Impossible d'ouvrir le dossier: " + e.getMessage());
        }
    }
    
    private Image convertToJavaFXImage(BufferedImage bufferedImage) {
        try {
            // Sauvegarde temporaire pour conversion
            Path tempFile = Files.createTempFile("scanned", ".png");
            ImageIO.write(bufferedImage, "PNG", tempFile.toFile());
            
            Image fxImage = new Image(tempFile.toUri().toString());
            
            // Nettoyage du fichier temporaire
            Files.deleteIfExists(tempFile);
            
            return fxImage;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
} 