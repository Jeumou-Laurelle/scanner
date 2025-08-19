# Application de Gestion de Scanner - JavaFX

Cette application Java avec JavaFX permet de gérer un scanner et d'afficher les documents scannés.

## Prérequis

- Java 11 ou supérieur
- Maven 3.6 ou supérieur
- JavaFX (inclus dans les dépendances Maven)

## Installation

1. **Cloner ou télécharger le projet**
2. **Ouvrir un terminal dans le dossier du projet**
3. **Installer les dépendances Maven :**
   ```bash
   mvn clean install
   ```

## Utilisation

### Lancer l'application
```bash
mvn javafx:run
```

### Fonctionnalités

- **Scanner un document** : Cliquez sur "Scanner un document" pour lancer le scan
- **Charger une image** : Chargez une image existante depuis votre ordinateur
- **Effacer** : Efface l'image affichée

### Interface

L'application dispose d'une interface graphique moderne avec :
- Boutons pour les actions principales
- Zone d'affichage de l'image scannée
- Indicateur de statut

## Structure du projet

```
ScannerJavaApp/
├── src/main/java/com/scannerapp/
│   ├── ScannerApp.java          # Classe principale JavaFX
│   └── ScannerManager.java      # Gestionnaire de scanner
├── pom.xml                      # Configuration Maven
└── README.md                    # Ce fichier
```

## Développement

### Ajouter une vraie intégration TWAIN

Pour une vraie intégration avec un scanner TWAIN, vous pouvez :

1. **Utiliser Morena** (bibliothèque TWAIN pour Java)
2. **Utiliser JTwain**
3. **Intégrer avec une application externe** (comme NAPS2)

### Exemple d'intégration Morena

```java
// Ajouter la dépendance Morena dans pom.xml
<dependency>
    <groupId>com.github.morena</groupId>
    <artifactId>morena</artifactId>
    <version>1.0.0</version>
</dependency>

// Dans ScannerManager.java, remplacer simulateScan() par :
private BufferedImage realScan() {
    // Code d'intégration Morena
    // ...
}
```

## Résolution de problèmes

### Erreur "JavaFX runtime components are missing"
- Assurez-vous d'utiliser Java 11+ avec JavaFX
- Vérifiez que les dépendances Maven sont correctement installées

### Scanner non détecté
- Vérifiez que les pilotes TWAIN sont installés
- Testez avec une vraie bibliothèque TWAIN (Morena, JTwain)

## Licence

Ce projet est fourni à des fins éducatives et de démonstration. 