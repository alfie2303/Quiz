package quizlogic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Repräsentiert ein Thema im Quiz mit Titel, Beschreibungstext und zugehörigen Fragen.
 */
public class Thema extends QObject implements Serializable { // *** SERIALIZABLE HINZUGEFÜGT ***
    private static final long serialVersionUID = 1L; // *** NEU HINZUGEFÜGT ***

    /** Titel des Themas */
    private String title;

    /** Beschreibungstext des Themas */
    private String text;

    /** Liste der Fragen zu diesem Thema */
    private ArrayList<Question> questions;

    /**
     * Erzeugt ein neues Thema mit leerer Fragensammlung.
     */
    public Thema() {
        super(); // *** QObject Konstruktor aufrufen ***
        questions = new ArrayList<>();
    }

    // *** NEUER KONSTRUKTOR MIT TITEL HINZUGEFÜGT ***
    /**
     * Erzeugt ein neues Thema mit Titel.
     * @param title Titel des Themas
     */
    public Thema(String title) {
        this();
        this.title = title;
    }

    /**
     * Fügt eine Frage zur Liste hinzu.
     * @param q Frage zum Hinzufügen
     */
    public void addQuestion(Question q) {
        if (questions == null) {
            questions = new ArrayList<>();
        }
        questions.add(q);
    }

    /**
     * Liefert die Fragenliste.
     * @return Liste von Fragen
     */
    public ArrayList<Question> getQuestions() {
        return questions;
    }

    /**
     * Setzt die Fragenliste.
     * @param questions Neue Liste von Fragen
     */
    public void setQuestions(ArrayList<Question> questions) {
        this.questions = questions;
    }

    // *** ÜBERLADENE SETTERS-METHODE MIT LIST HINZUGEFÜGT ***
    /**
     * Setzt die Fragenliste (List-Variant).
     * @param questions Neue Liste von Fragen als List
     */
    public void setQuestions(List<Question> questions) {
        this.questions = new ArrayList<>(questions);
    }

    /**
     * Liefert den Titel des Themas.
     * @return Titel-String
     */
    public String getTitle() {
        return title;
    }

    /**
     * Setzt den Titel des Themas.
     * @param title Neuer Titel
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Liefert den Beschreibungstext.
     * @return Text-String
     */
    public String getText() {
        return text;
    }

    /**
     * Setzt den Beschreibungstext des Themas.
     * @param text Neuer Beschreibungstext
     */
    public void setText(String text) {
        this.text = text;
    }
}
