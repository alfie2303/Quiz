package persistence.serilization;

import persistence.DataAccesObject;

/**
 * Repräsentiert eine Antwort auf eine Quizfrage.
 * Enthält Text und Korrektheitsstatus.
 * Nur Persistence-Ebene, keine quizlogic-Abhängigkeiten!
 */
public class Answer extends DataAccesObject {
    
    /** Text der Antwort */
    private String text;
    
    /** Gibt an, ob die Antwort korrekt ist */
    private boolean correct;
    
    /**
     * Standardkonstruktor für Serialisierung
     */
    public Answer() {
        super();
    }
    
    /**
     * Konstruktor mit Text und Korrektheitsstatus
     */
    public Answer(String text, boolean correct) {
        super();
        this.text = text;
        this.correct = correct;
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
}
