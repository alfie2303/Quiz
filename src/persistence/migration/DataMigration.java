package persistence.migration;

import persistence.mariaDB.QuizDatabaseManager;
import persistence.serilization.QuizDataManager;
import persistence.serilization.Thema;

public class DataMigration {
    
    public static void migrateFromFilesToDatabase() {
        System.out.println("Starte Datenmigration von Dateien zu MariaDB...");
        
        // Alte Daten laden
        QuizDataManager fileManager = new QuizDataManager();
        var themen = fileManager.getAllThemes();
        
        // Neue DB-Verbindung
        QuizDatabaseManager dbManager = new QuizDatabaseManager();
        
        int erfolg = 0;
        int fehler = 0;
        
        for (Thema thema : themen) {
            System.out.println("Migriere Thema: " + thema.getTitle());
            String result = dbManager.saveTheme(thema);
            
            if (result == null) {
                erfolg++;
                System.out.println("✓ Erfolgreich: " + thema.getTitle());
            } else {
                fehler++;
                System.err.println("✗ Fehler bei " + thema.getTitle() + ": " + result);
            }
        }
        
        System.out.println("\nMigration abgeschlossen:");
        System.out.println("Erfolgreich: " + erfolg + " Themen");
        System.out.println("Fehler: " + fehler + " Themen");
    }
    
    public static void main(String[] args) {
        migrateFromFilesToDatabase();
    }
}
