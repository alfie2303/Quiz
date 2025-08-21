package persistence.mariaDB;

import java.sql.*;

/**
 * Automatische Datenbank-Erstellung für das Quiz-System.
 * Erstellt Datenbank und alle benötigten Tabellen beim ersten Start.
 */
public class DatabaseSetup {
    
    private static final String SERVER_URL = "jdbc:mariadb://localhost:3306/";
    private static final String DB_NAME = "quiz_db";
    private static final String DB_URL = SERVER_URL + DB_NAME;
    private static final String USER = "root";  // Anpassen!
    private static final String PASSWORD = "";  // Anpassen!
    
    /**
     * Erstellt die komplette Datenbankstruktur falls sie nicht existiert.
     * @return true bei Erfolg, false bei Fehler
     */
    public static boolean setupDatabase() {
        System.out.println("Starte Datenbank-Setup...");
        
        try {
            // 1. MariaDB JDBC Driver laden
            Class.forName("org.mariadb.jdbc.Driver");
            
            // 2. Datenbank erstellen
            if (!createDatabase()) {
                return false;
            }
            
            // 3. Tabellen erstellen
            if (!createTables()) {
                return false;
            }
            
            System.out.println("✓ Datenbank-Setup erfolgreich abgeschlossen!");
            return true;
            
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MariaDB JDBC Driver nicht gefunden!");
            System.err.println("Bitte mariadb-java-client.jar zur Classpath hinzufügen.");
            return false;
        }
    }
    
    /**
     * Erstellt die Datenbank falls sie nicht existiert.
     */
    private static boolean createDatabase() {
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE DATABASE IF NOT EXISTS " + DB_NAME + 
                        " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
            
            stmt.executeUpdate(sql);
            System.out.println("✓ Datenbank '" + DB_NAME + "' erstellt oder existiert bereits");
            return true;
            
        } catch (SQLException e) {
            System.err.println("✗ Fehler beim Erstellen der Datenbank: " + e.getMessage());
            System.err.println("Überprüfen Sie MariaDB-Server und Anmeldedaten!");
            return false;
        }
    }
    
    /**
     * Erstellt alle benötigten Tabellen mit korrekten Beziehungen.
     */
    private static boolean createTables() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            // 1. Themes-Tabelle
            String createThemesTable = """
                CREATE TABLE IF NOT EXISTS themes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(255) NOT NULL UNIQUE,
                    description TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    INDEX idx_title (title)
                )
                """;
            
            stmt.executeUpdate(createThemesTable);
            System.out.println("✓ Tabelle 'themes' erstellt");
            
            // 2. Questions-Tabelle
            String createQuestionsTable = """
                CREATE TABLE IF NOT EXISTS questions (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(255) NOT NULL,
                    question_text TEXT NOT NULL,
                    theme_id INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    INDEX idx_theme_id (theme_id),
                    INDEX idx_title (title),
                    FOREIGN KEY (theme_id) REFERENCES themes(id) ON DELETE CASCADE
                )
                """;
            
            stmt.executeUpdate(createQuestionsTable);
            System.out.println("✓ Tabelle 'questions' erstellt");
            
            // 3. Answers-Tabelle
            String createAnswersTable = """
                CREATE TABLE IF NOT EXISTS answers (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    answer_text VARCHAR(500) NOT NULL,
                    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
                    question_id INT NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_question_id (question_id),
                    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
                )
                """;
            
            stmt.executeUpdate(createAnswersTable);
            System.out.println("✓ Tabelle 'answers' erstellt");
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("✗ Fehler beim Erstellen der Tabellen: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Testet die Datenbankverbindung.
     * @return true wenn Verbindung erfolgreich
     */
    public static boolean testConnection() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD)) {
            System.out.println("✓ Datenbankverbindung erfolgreich getestet");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Datenbankverbindung fehlgeschlagen: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Fügt Beispieldaten hinzu (optional für Tests).
     */
    public static void insertSampleData() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASSWORD)) {
            
            // Beispiel-Thema einfügen
            String insertTheme = "INSERT IGNORE INTO themes (title, description) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertTheme, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, "Java Grundlagen");
                stmt.setString(2, "Grundlegende Konzepte der Java-Programmierung");
                
                int affected = stmt.executeUpdate();
                if (affected > 0) {
                    ResultSet keys = stmt.getGeneratedKeys();
                    if (keys.next()) {
                        int themeId = keys.getInt(1);
                        insertSampleQuestion(conn, themeId);
                        System.out.println("✓ Beispieldaten eingefügt");
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Fehler beim Einfügen der Beispieldaten: " + e.getMessage());
        }
    }
    
    private static void insertSampleQuestion(Connection conn, int themeId) throws SQLException {
        // Beispiel-Frage einfügen
        String insertQuestion = "INSERT INTO questions (title, question_text, theme_id) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertQuestion, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, "Was ist Java?");
            stmt.setString(2, "Java ist eine...");
            stmt.setInt(3, themeId);
            
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int questionId = keys.getInt(1);
                insertSampleAnswers(conn, questionId);
            }
        }
    }
    
    private static void insertSampleAnswers(Connection conn, int questionId) throws SQLException {
        String insertAnswer = "INSERT INTO answers (answer_text, is_correct, question_id) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertAnswer)) {
            
            // Korrekte Antwort
            stmt.setString(1, "Objektorientierte Programmiersprache");
            stmt.setBoolean(2, true);
            stmt.setInt(3, questionId);
            stmt.executeUpdate();
            
            // Falsche Antworten
            stmt.setString(1, "Skriptsprache");
            stmt.setBoolean(2, false);
            stmt.setInt(3, questionId);
            stmt.executeUpdate();
            
            stmt.setString(1, "Datenbank");
            stmt.setBoolean(2, false);
            stmt.setInt(3, questionId);
            stmt.executeUpdate();
        }
    }
    
    /**
     * Standalone-Ausführung für manuelles Setup.
     */
    public static void main(String[] args) {
        System.out.println("=== Quiz Database Setup ===");
        
        if (setupDatabase()) {
            if (testConnection()) {
                System.out.println("\nMöchten Sie Beispieldaten einfügen? (Auskommentieren falls gewünscht)");
                // insertSampleData();  // Auskommentieren um Beispieldaten hinzuzufügen
            }
        } else {
            System.err.println("Database-Setup fehlgeschlagen!");
            System.exit(1);
        }
    }
}
