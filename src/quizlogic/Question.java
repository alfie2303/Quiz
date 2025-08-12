package quizlogic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Repräsentiert eine Quizfrage mit Titel, Text, Thema und Antworten.
 */
public class Question extends QObject implements Serializable { // *** SERIALIZABLE HINZUGEFÜGT ***
    private static final long serialVersionUID = 1L; // *** NEU HINZUGEFÜGT ***

    /** Titel der Frage */
    private String title;

    /** Text der Frage */
    private String text;

    /** Zugehöriges Thema dieser Frage */
    private Thema thema;

    /** Liste der Antwortmöglichkeiten */
    private ArrayList<Answer> answers;

    // *** NEUER STANDARDKONSTRUKTOR HINZUGEFÜGT ***
    /**
     * Standardkonstruktor für Serialisierung
     */
    public Question() {
        super();
        this.answers = new ArrayList<>();
    }

    /**
     * Erzeugt eine neue Frage, die einem Thema zugeordnet wird.
     * @param thema Zugehöriges Thema
     */
    public Question(Thema thema) {
        super();
        this.thema = thema;
        this.answers = new ArrayList<>();
    }

    /**
     * Liefert die Antwortliste dieser Frage.
     * @return Liste der Antworten
     */
    public ArrayList<Answer> getAnswers() {
        return answers;
    }

    // *** NEUE SETTERS-METHODE HINZUGEFÜGT ***
    /**
     * Setzt die Antwortliste dieser Frage.
     * @param answers Neue Antwortliste
     */
    public void setAnswers(ArrayList<Answer> answers) {
        this.answers = answers;
    }

    // *** ÜBERLADENE SETTERS-METHODE MIT LIST HINZUGEFÜGT ***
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
        if (answers == null)
            answers = new ArrayList<>();
        answers.add(a);
    }

    /**
     * Liefert das zugeordnete Thema.
     * @return Thema-Objekt
     */
    public Thema getThema() {
        return thema;
    }

    /**
     * Setzt das Thema dieser Frage.
     * @param thema Neues Thema
     */
    public void setThema(Thema thema) {
        this.thema = thema;
    }

    /**
     * Liefert den Titel der Frage.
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
}
