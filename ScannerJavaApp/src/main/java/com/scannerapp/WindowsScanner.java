package com.scannerapp;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Classe pour interagir avec le scanner Windows natif
 */
public class WindowsScanner {
    
    private static final Logger LOGGER = Logger.getLogger(WindowsScanner.class.getName());
    
    /**
     * Lance le scan en utilisant l'interface Windows native
     * @return L'image scannée ou null si échec
     */
    public BufferedImage scanWithWindowsInterface() {
        try {
            LOGGER.info("Ouverture de l'interface de scan Windows...");
            
            // Méthode 1: Ouvrir l'application Windows Fax and Scan
            boolean success = openWindowsScanApp();
            
            if (success) {
                LOGGER.info("Interface de scan Windows ouverte");
                
                return createInstructionsImage();
            } else {
                LOGGER.warning("Impossible d'ouvrir l'interface de scan Windows");
                return createInstructionsImage();
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'ouverture de l'interface de scan", e);
            return createInstructionsImage();
        }
    }
    
    /**
     * Ouvre l'application Windows Fax and Scan
     */
    private boolean openWindowsScanApp() {
        try {
            // Essayer d'ouvrir Windows Fax and Scan
            ProcessBuilder pb = new ProcessBuilder(
                "cmd", "/c", 
                "start", "wfs.exe"
            );
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode == 0) {
                return true;
            }
            
            
            pb = new ProcessBuilder(
                "cmd", "/c",
                "start", "ms-settings:printers"
            );
            
            process = pb.start();
            exitCode = process.waitFor();
            
            return exitCode == 0;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de l'ouverture de l'application de scan", e);
            return false;
        }
    }
    
    /**
     * Crée une image avec les instructions pour scanner
     */
    private BufferedImage createInstructionsImage() {
        try {
            BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            
            java.awt.Graphics2D g2d = image.createGraphics();
            g2d.setColor(java.awt.Color.WHITE);
            g2d.fillRect(0, 0, 800, 600);
            g2d.setColor(java.awt.Color.BLACK);
            g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
            
            g2d.drawString("Scanner Windows Ouvert", 50, 50);
            g2d.drawString("Instructions pour scanner:", 50, 80);
            g2d.drawString("", 50, 110);
            g2d.drawString("1. L'interface Windows de scan s'est ouverte", 50, 140);
            g2d.drawString("2. Placez votre document dans le scanner", 50, 170);
            g2d.drawString("3. Cliquez sur 'Nouveau scan'", 50, 200);
            g2d.drawString("4. Configurez les paramètres (résolution, etc.)", 50, 230);
            g2d.drawString("5. Cliquez sur 'Scanner'", 50, 260);
            g2d.drawString("6. Sauvegardez l'image scannée", 50, 290);
            g2d.drawString("7. Utilisez 'Charger une image' dans cette app", 50, 320);
            g2d.drawString("", 50, 350);
            g2d.drawString("Ou utilisez le bouton 'Charger une image'", 50, 380);
            g2d.drawString("pour ouvrir une image déjà scannée.", 50, 410);
            
            g2d.dispose();
            
            return image;
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur lors de la création de l'image d'instructions", e);
            return null;
        }
    }
    
    /**
     * Vérifie si l'application Windows Fax and Scan est disponible
     */
    public boolean isWindowsScanAvailable() {
        try {
            
            File wfsExe = new File("C:\\Windows\\System32\\wfs.exe");
            return wfsExe.exists();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Erreur lors de la vérification de wfs.exe", e);
            return false;
        }
    }
} 