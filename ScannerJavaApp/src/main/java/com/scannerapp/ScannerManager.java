package com.scannerapp;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.List;
import java.util.ArrayList;


public class ScannerManager {
    
    private static final Logger LOGGER = Logger.getLogger(ScannerManager.class.getName());
    private WindowsScanner windowsScanner;
    
    public ScannerManager() {
        LOGGER.info("ScannerManager initialisé");
        windowsScanner = new WindowsScanner();
    }
    
    /**
     * Lance le scan d'un document
     * @return L'image scannée ou null si échec
     */
    public BufferedImage scanDocument() {
        try {
            LOGGER.info("Démarrage du scan avec interface Windows...");
            
           
            return windowsScanner.scanWithWindowsInterface();
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors du scan", e);
            return simulateScan();
        }
    }
    
    /**
     * Simulation d'un scan (fallback)
     */
    private BufferedImage simulateScan() {
        try {
            // Création d'une image de test
            BufferedImage testImage = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            
            // Dessiner quelque chose sur l'image de test
            java.awt.Graphics2D g2d = testImage.createGraphics();
            g2d.setColor(java.awt.Color.WHITE);
            g2d.fillRect(0, 0, 800, 600);
            g2d.setColor(java.awt.Color.BLACK);
            g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
            g2d.drawString("Document Scanné", 50, 100);
            g2d.drawString("(Simulation - Scanner non connecté)", 50, 150);
            g2d.drawString("Date: " + java.time.LocalDate.now(), 50, 200);
            g2d.drawString("Pour un vrai scan:", 50, 250);
            g2d.drawString("1. Connectez votre scanner", 50, 280);
            g2d.drawString("2. Installez les pilotes", 50, 310);
            g2d.drawString("3. Utilisez l'interface Windows", 50, 340);
            g2d.dispose();
            
            LOGGER.info("Scan simulé terminé");
            return testImage;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la simulation du scan", e);
            return null;
        }
    }
    
    /**
     * Vérifie si un scanner est disponible
     * @return true si un scanner est détecté
     */
    public boolean isScannerAvailable() {
        try {
            return windowsScanner.isWindowsScanAvailable();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Erreur lors de la vérification du scanner", e);
            return false;
        }
    }
    
    /**
     * Obtient la liste des scanners disponibles
     * @return Liste des noms de scanners
     */
    public String[] getAvailableScanners() {
        List<String> scanners = new ArrayList<>();
        scanners.add("Scanner Windows (Interface native)");
        if (windowsScanner.isWindowsScanAvailable()) {
            scanners.add("Windows Fax and Scan");
        }
        return scanners.toArray(new String[0]);
    }
    
    /**
     * Sauvegarde l'image scannée
     * @param image L'image à sauvegarder
     * @param filePath Le chemin de sauvegarde
     * @return true si la sauvegarde a réussi
     */
    public boolean saveScannedImage(BufferedImage image, String filePath) {
        try {
            File outputFile = new File(filePath);
            return ImageIO.write(image, "PNG", outputFile);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la sauvegarde", e);
            return false;
        }
    }
} 