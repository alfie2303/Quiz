package quizlogic;

import java.io.Serializable;

/**
 * Repräsentiert eine Antwort auf eine Quizfrage.
 * Enthält Text, Korrektheitsstatus und die zugehörige Frage.
 */
public class Answer extends QObject implements Serializable { // *** SERIALIZABLE HINZUGEFÜGT ***
    private static final long serialVersionUID = 1L; // *** NEU HINZUGEFÜGT ***

    /** Maximale Anzahl von Antworten pro Frage */
    public static final int MAX_ANWERS = 4;

    /** Text der Antwort */
    private String text;

    /** Gibt an, ob die Antwort korrekt ist */
    private boolean correct;

    /** Referenz auf die zugehörige Frage */
    private Question question;

    // *** NEUER KONSTRUKTOR OHNE PARAMETER HINZUGEFÜGT ***
    /**
     * Standardkonstruktor für Serialisierung
     */
    public Answer() {
        super();
    }

    // *** NEUER KONSTRUKTOR MIT TEXT UND CORRECT HINZUGEFÜGT ***
    /**
     * Konstruktor mit Text und Korrektheitsstatus
     */
    public Answer(String text, boolean correct) {
        super();
        this.text = text;
        this.correct = correct;
    }

    /**
     * Erstellt eine neue Antwort für die übergebene Frage.
     * @param question Die zugehörige Frage
     */
    public Answer(Question question) {
        super();
        this.question = question;
    }

    /**
     * Liefert den Text der Antwort.
     * @return Antworttext
     */
    public String getText() {
        return text;
    }

    /**
     * Setzt den Text der Antwort.
     * @param text Zu setzender Text
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Liefert den Korrektheitsstatus der Antwort.
     * @return true wenn Antwort korrekt, sonst false
     */
    public boolean isCorrect() {
        return correct;
    }

    /**
     * Setzt den Korrektheitsstatus der Antwort.
     * @param correct true wenn Antwort korrekt sein soll
     */
    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

    /**
     * Liefert die zugehörige Frage.
     * @return Frage-Objekt
     */
    public Question getQuestion() {
        return question;
    }

    /**
     * Setzt die zugehörige Frage.
     * @param question Frage-Objekt
     */
    public void setQuestion(Question question) {
        this.question = question;
    }
}
