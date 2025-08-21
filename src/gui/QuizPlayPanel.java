package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Hauptpanel für das Quiz-Tab.
 * Links: QuestionPanel (Quiz-Modus) für Frageanzeige
 * Rechts: LoesungViewPanel für Navigation
 */
public class QuizPlayPanel extends JPanel {
    
    /** Panel für Quiz-Frageanzeige (links) */
    private QuestionPanel questionPanel;
    
    /** Panel für Lösung und Navigation (rechts) */
    private LoesungViewPanel loesungViewPanel;
    
    /**
     * Erstellt das Quiz-Play Panel.
     */
    public QuizPlayPanel() {
        initComponents();
        initLayout();
    }
    
    /**
     * Initialisiert die Komponenten.
     */
    private void initComponents() {
        questionPanel = new QuestionPanel();
        loesungViewPanel = new LoesungViewPanel();
    }
    
    /**
     * Initialisiert das Layout.
     */
    private void initLayout() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        
        add(questionPanel);
        add(Box.createHorizontalStrut(18)); // Wie in anderen Tabs
        add(loesungViewPanel);
    }
    
    /**
     * Gibt das Question Panel zurück.
     * @return QuestionPanel für Frageanzeige
     */
    public QuestionPanel getQuestionPanel() {
        return questionPanel;
    }
    
    /**
     * Gibt das Loesung View Panel zurück.
     * @return LoesungViewPanel für Navigation
     */
    public LoesungViewPanel getLoesungViewPanel() {
        return loesungViewPanel;
    }
    
    /**
     * Setzt das QuestionPanel in den Quiz-Modus.
     * @param quizMode true für Quiz-Modus
     */
    public void setQuizMode(boolean quizMode) {
        questionPanel.setQuizMode(quizMode);
    }
}
