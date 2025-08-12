package persistence.serilization;

import java.util.ArrayList;
import java.util.List;

import persistence.DataAccesObject;

/**
 * Repräsentiert eine Quizfrage mit Titel, Text, Thema und Antworten.
 * Nur Persistence-Ebene, keine quizlogic-Abhängigkeiten!
 */
public class Question extends DataAccesObject {
    
    /** Titel (Überschrift) der Frage */
    private String title;
    
    /** Text der Frage */
    private String text;
    
    /** ID des zugehörigen Themas */
    private int themeId = -1;
    
    /** Titel des zugehörigen Themas (für einfacheren Zugriff) */
    private String themeTitle;
    
    /** Liste der Antwortmöglichkeiten */
    private ArrayList<Answer> answers;
    
    /**
     * Standardkonstruktor für Serialisierung
     */
    public Question() {
        super();
        this.answers = new ArrayList<>();
    }
    
    /**
     * Liefert den Fragentitel.
     * @return Titel als String
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * Setzt den Titel der Frage.
     * @param title Neuer Titel
     */
    public void setTitle(String title) {
        this.title = title;
    }
    
    /**
     * Liefert den Fragetext.
     * @return Frage als String
     */
    public String getText() {
        return text;
    }
    
    /**
     * Setzt den Fragetext.
     * @param text Neuer Fragetext
     */
    public void setText(String text) {
        this.text = text;
    }
    
    /**
     * Liefert die ID des zugehörigen Themas.
     * @return Thema-ID
     */
    public int getThemeId() {
        return themeId;
    }
    
    /**
     * Setzt die ID des zugehörigen Themas.
     * @param themeId Neue Thema-ID
     */
    public void setThemeId(int themeId) {
        this.themeId = themeId;
    }
    
    /**
     * Liefert den Titel des zugehörigen Themas.
     * @return Thema-Titel
     */
    public String getThemeTitle() {
        return themeTitle;
    }
    
    /**
     * Setzt den Titel des zugehörigen Themas.
     * @param themeTitle Neuer Thema-Titel
     */
    public void setThemeTitle(String themeTitle) {
        this.themeTitle = themeTitle;
    }
    
    /**
     * Liefert die Antwortliste dieser Frage.
     * @return Liste der Antworten
     */
    public ArrayList<Answer> getAnswers() {
        return answers;
    }
    
    /**
     * Setzt die Antwortliste dieser Frage.
     * @param answers Neue Antwortliste
     */
    public void setAnswers(ArrayList<Answer> answers) {
        this.answers = answers;
    }
    
    /**
     * Setzt die Antwortliste dieser Frage (List-Variant).
     * @param answers Neue Antwortliste als List
     */
    public void setAnswers(List<Answer> answers) {
        this.answers = new ArrayList<>(answers);
    }
    
    /**
     * Fügt eine neue Antwort zur Liste hinzu.
     * @param a Antwort zum Hinzufügen
     */
    public void addAnswer(Answer a) {
        if (answers == null) {
            answers = new ArrayList<>();
        }
        answers.add(a);
    }
}
