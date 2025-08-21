package gui;

/**
 * Delegator-Interface für Quiz-Spielmodus Aktionen.
 */
public interface QuizPlayDelegator {
    /** Startet ein neues Quiz für das ausgewählte Thema. */
    void startQuiz();
    
    /** Übermittelt die Antwort und geht zur nächsten Frage. */
    void submitAnswer();
    
    /** Zeigt die Lösung der aktuellen Frage an. */
    void showSolution();
    
    /** Beendet das aktuelle Quiz. */
    void finishQuiz();
    
    /** Reagiert auf Themen-Auswahl. */
    void onThemeSelection();
    
    /** Geht zur vorherigen Frage zurück. */
    void previousQuestion();
}

