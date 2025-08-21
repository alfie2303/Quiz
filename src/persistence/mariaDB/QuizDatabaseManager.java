package persistence.mariaDB;

import java.sql.*;
import java.util.ArrayList;
import persistence.QuizDataInterface;
import persistence.serilization.Answer;
import persistence.serilization.Question;
import persistence.serilization.Thema;

/**
 * MariaDB-Implementation des QuizDataInterface.
 * Ersetzt die Serialisierung durch Datenbankzugriffe.
 * Automatisches Database-Setup beim ersten Start.
 */
public class QuizDatabaseManager implements QuizDataInterface {
    
    private static final String DB_URL = "jdbc:mariadb://localhost:3306/quiz_db";
    private static final String DB_USER = "root";  // Anpassen!
    private static final String DB_PASSWORD = "";  // Anpassen!
    
    // Singleton für automatisches Setup
    private static boolean databaseInitialized = false;
    
    /**
     * Stellt eine Datenbankverbindung her und führt bei Bedarf Setup durch.
     */
    private Connection getConnection() throws SQLException {
        // Beim ersten Aufruf: Database-Setup prüfen
        if (!databaseInitialized) {
            initializeDatabase();
            databaseInitialized = true;
        }
        
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MariaDB JDBC Driver nicht gefunden", e);
        }
    }
    
    /**
     * Führt automatisches Database-Setup durch falls nötig.
     */
    private void initializeDatabase() {
        System.out.println("Prüfe Datenbank-Verfügbarkeit...");
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Verbindung erfolgreich - Datenbank existiert bereits
            System.out.println("✓ Datenbank verfügbar");
        } catch (SQLException e) {
            // Datenbank existiert nicht - Setup durchführen
            System.out.println("Datenbank nicht gefunden - führe Setup durch...");
            if (!DatabaseSetup.setupDatabase()) {
                throw new RuntimeException("Database-Setup fehlgeschlagen!");
            }
        }
    }
    
    @Override
    public ArrayList<Thema> getAllThemes() {
        ArrayList<Thema> themen = new ArrayList<>();
        String sql = "SELECT id, title, description FROM themes ORDER BY title";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Thema thema = new Thema(rs.getString("title"));
                thema.setId(rs.getInt("id"));
                thema.setText(rs.getString("description"));
                
                // Fragen für dieses Thema laden
                thema.setQuestions(getQuestionsFor(thema));
                themen.add(thema);
            }
            
            System.out.println("Gefundene Themen aus Datenbank: " + themen.size());
            
        } catch (SQLException e) {
            System.err.println("Fehler beim Laden der Themen: " + e.getMessage());
            e.printStackTrace();
        }
        return themen;
    }
    
    @Override
    public ArrayList<Question> getQuestionsFor(Thema thema) {
        ArrayList<Question> questions = new ArrayList<>();
        String sql = "SELECT id, title, question_text FROM questions WHERE theme_id = ? ORDER BY title";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, thema.getId());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Question question = new Question();
                question.setId(rs.getInt("id"));
                question.setTitle(rs.getString("title"));
                question.setText(rs.getString("question_text"));
                question.setThemeId(thema.getId());
                question.setThemeTitle(thema.getTitle());
                
                // Antworten für diese Frage laden
                question.setAnswers(getAnswerFor(question));
                questions.add(question);
            }
        } catch (SQLException e) {
            System.err.println("Fehler beim Laden der Fragen für Thema '" + thema.getTitle() + "': " + e.getMessage());
        }
        return questions;
    }
    
    @Override
    public ArrayList<Answer> getAnswerFor(Question question) {
        ArrayList<Answer> answers = new ArrayList<>();
        String sql = "SELECT id, answer_text, is_correct FROM answers WHERE question_id = ? ORDER BY id";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, question.getId());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Answer answer = new Answer();
                answer.setId(rs.getInt("id"));
                answer.setText(rs.getString("answer_text"));
                answer.setCorrect(rs.getBoolean("is_correct"));
                answers.add(answer);
            }
        } catch (SQLException e) {
            System.err.println("Fehler beim Laden der Antworten für Frage '" + question.getTitle() + "': " + e.getMessage());
        }
        return answers;
    }
    
    @Override
    public String saveTheme(Thema thema) {
        if (thema.getId() == -1) {
            return insertTheme(thema);
        } else {
            return updateTheme(thema);
        }
    }
    
    private String insertTheme(Thema thema) {
        String sql = "INSERT INTO themes (title, description) VALUES (?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, thema.getTitle());
            stmt.setString(2, thema.getText());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    thema.setId(keys.getInt(1));
                    System.out.println("Neues Thema erstellt: " + thema.getTitle() + " (ID: " + thema.getId() + ")");
                }
                return null; // Erfolg
            }
            return "Keine Zeile eingefügt";
            
        } catch (SQLException e) {
            return "Fehler beim Speichern des Themas: " + e.getMessage();
        }
    }
    
    private String updateTheme(Thema thema) {
        String sql = "UPDATE themes SET title = ?, description = ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, thema.getTitle());
            stmt.setString(2, thema.getText());
            stmt.setInt(3, thema.getId());
            
            int affected = stmt.executeUpdate();
            System.out.println("Thema aktualisiert: " + thema.getTitle());
            return affected > 0 ? null : "Keine Zeile aktualisiert";
            
        } catch (SQLException e) {
            return "Fehler beim Aktualisieren des Themas: " + e.getMessage();
        }
    }
    
    @Override
    public String saveQuestion(Question question) {
        try {
            Connection conn = getConnection();
            conn.setAutoCommit(false); // Transaction starten
            
            try {
                // 1. Thema finden oder erstellen
                Thema thema = findOrCreateTheme(conn, question.getThemeTitle());
                question.setThemeId(thema.getId());
                
                // 2. Frage speichern oder aktualisieren
                String result = saveQuestionToDb(conn, question);
                if (result != null) {
                    conn.rollback();
                    return result;
                }
                
                // 3. Antworten speichern
                result = saveAnswersToDb(conn, question);
                if (result != null) {
                    conn.rollback();
                    return result;
                }
                
                conn.commit();
                System.out.println("Frage erfolgreich gespeichert: " + question.getTitle());
                return null; // Erfolg
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
                conn.close();
            }
            
        } catch (SQLException e) {
            return "Fehler beim Speichern der Frage: " + e.getMessage();
        }
    }
    
    private Thema findOrCreateTheme(Connection conn, String themeTitle) throws SQLException {
        // Thema suchen
        String searchSql = "SELECT id, title, description FROM themes WHERE title = ?";
        try (PreparedStatement stmt = conn.prepareStatement(searchSql)) {
            stmt.setString(1, themeTitle);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Thema thema = new Thema(rs.getString("title"));
                thema.setId(rs.getInt("id"));
                thema.setText(rs.getString("description"));
                System.out.println("Existierendes Thema gefunden: " + thema.getTitle());
                return thema;
            }
        }
        
        // Neues Thema erstellen
        String insertSql = "INSERT INTO themes (title, description) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, themeTitle);
            stmt.setString(2, ""); // Leere Beschreibung
            
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                Thema thema = new Thema(themeTitle);
                thema.setId(keys.getInt(1));
                System.out.println("Neues Thema erstellt: " + thema.getTitle() + " (ID: " + thema.getId() + ")");
                return thema;
            }
        }
        throw new SQLException("Konnte Thema nicht erstellen");
    }
    
    private String saveQuestionToDb(Connection conn, Question question) throws SQLException {
        if (question.getId() == -1) {
            // Neue Frage
            String sql = "INSERT INTO questions (title, question_text, theme_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, question.getTitle());
                stmt.setString(2, question.getText());
                stmt.setInt(3, question.getThemeId());
                
                stmt.executeUpdate();
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    question.setId(keys.getInt(1));
                    System.out.println("Neue Frage erstellt: " + question.getTitle() + " (ID: " + question.getId() + ")");
                }
            }
        } else {
            // Frage aktualisieren
            String sql = "UPDATE questions SET title = ?, question_text = ?, theme_id = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, question.getTitle());
                stmt.setString(2, question.getText());
                stmt.setInt(3, question.getThemeId());
                stmt.setInt(4, question.getId());
                stmt.executeUpdate();
                System.out.println("Frage aktualisiert: " + question.getTitle());
            }
        }
        return null;
    }
    
    private String saveAnswersToDb(Connection conn, Question question) throws SQLException {
        // Alte Antworten löschen
        String deleteSql = "DELETE FROM answers WHERE question_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
            stmt.setInt(1, question.getId());
            int deleted = stmt.executeUpdate();
            System.out.println("Alte Antworten gelöscht: " + deleted);
        }
        
        // Neue Antworten einfügen
        if (question.getAnswers() != null && !question.getAnswers().isEmpty()) {
            String insertSql = "INSERT INTO answers (answer_text, is_correct, question_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                for (Answer answer : question.getAnswers()) {
                    stmt.setString(1, answer.getText());
                    stmt.setBoolean(2, answer.isCorrect());
                    stmt.setInt(3, question.getId());
                    stmt.addBatch();
                }
                int[] results = stmt.executeBatch();
                System.out.println("Neue Antworten erstellt: " + results.length);
            }
        }
        return null;
    }
    
    @Override
    public String deleteQuestion(Question question) {
        String sql = "DELETE FROM questions WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, question.getId());
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                System.out.println("Frage gelöscht: " + question.getTitle());
                return null; // Erfolg
            } else {
                return "Frage nicht gefunden";
            }
            
        } catch (SQLException e) {
            return "Fehler beim Löschen der Frage: " + e.getMessage();
        }
    }
    
    @Override
    public String deleteTheme(Thema thema) {
        // Erst prüfen ob das Thema Fragen hat
        try (Connection conn = getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM questions WHERE theme_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, thema.getId());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return "Thema kann nicht gelöscht werden: Enthält noch " + rs.getInt(1) + " Fragen";
                }
            }
            
            // Thema löschen
            String sql = "DELETE FROM themes WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, thema.getId());
                int affected = stmt.executeUpdate();
                
                if (affected > 0) {
                    System.out.println("Thema gelöscht: " + thema.getTitle());
                    return null; // Erfolg
                } else {
                    return "Thema nicht gefunden";
                }
            }
            
        } catch (SQLException e) {
            return "Fehler beim Löschen des Themas: " + e.getMessage();
        }
    }
    
    @Override
    public Question getRandomQuestion(int id) {
        String sql = "SELECT q.id, q.title, q.question_text, q.theme_id, t.title as theme_title " +
                    "FROM questions q JOIN themes t ON q.theme_id = t.id " +
                    "ORDER BY RAND() LIMIT 1";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                Question question = new Question();
                question.setId(rs.getInt("id"));
                question.setTitle(rs.getString("title"));
                question.setText(rs.getString("question_text"));
                question.setThemeId(rs.getInt("theme_id"));
                question.setThemeTitle(rs.getString("theme_title"));
                
                // Antworten laden
                question.setAnswers(getAnswerFor(question));
                return question;
            }
            
        } catch (SQLException e) {
            System.err.println("Fehler beim Laden einer Zufallsfrage: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Testet die Datenbankverbindung.
     * @return true wenn Verbindung erfolgreich
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✓ Datenbankverbindung erfolgreich getestet");
            return true;
        } catch (SQLException e) {
            System.err.println("✗ Datenbankverbindung fehlgeschlagen: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Gibt Statistiken über die Datenbank aus.
     */
    public void printStatistics() {
        try (Connection conn = getConnection()) {
            
            // Anzahl Themen
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM themes");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("📊 Themen in Datenbank: " + rs.getInt(1));
                }
            }
            
            // Anzahl Fragen
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM questions");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("📊 Fragen in Datenbank: " + rs.getInt(1));
                }
            }
            
            // Anzahl Antworten
            try (PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM answers");
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("📊 Antworten in Datenbank: " + rs.getInt(1));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Fehler beim Laden der Statistiken: " + e.getMessage());
        }
    }
}
