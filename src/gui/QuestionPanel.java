package gui;

import javax.swing.*;
import java.awt.*;
import persistence.serilization.Answer;
import persistence.serilization.Question;
import java.util.List;

/**
 * Panel zur Bearbeitung einer Einzel-Quizfrage, inklusive Titel, Text und Antworten.
 * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
 * Kann auch im readonly-Modus für Quiz-Anzeige verwendet werden.
 */
public class QuestionPanel extends JPanel {

    /** Panel für Thema, Titel und Fragetext */
    private ThemaTitelFragePanel themaTitelFragePanel;

    /** Panel für Antwortoptionen */
    private AntwortPanel antwortPanel;
    
    /** Ist das Panel im readonly Modus? */
    private boolean readonlyMode = false;
    
    /** Ist das Panel im Quiz-Modus? */
    private boolean quizMode = false;

    /**
     * Erstellt ein neues QuestionPanel mit Layout und Unter-Panels.
     */
    public QuestionPanel() {
        setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        themaTitelFragePanel = new ThemaTitelFragePanel();
        antwortPanel = new AntwortPanel();

        add(Box.createVerticalStrut(8));
        add(themaTitelFragePanel);
        add(Box.createVerticalStrut(14));
        add(antwortPanel);
        add(Box.createVerticalGlue());
    }

    
    /**
     * Füllt alle Felder des Panels mit Daten einer Frage, oder löscht die Felder, wenn Frage {@code null}.
     * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
     * @param q Die Frage zum Befüllen dieses Panels
     */
    public void fillWithData(Question q) {
        if (q == null) {
            getThemaFeld().setText("");
            getTitelFeld().setText("");
            getFrageFeld().setText("");
            JTextField[] antwortFelder = getAntwortFelder();
            JCheckBox[] richtigBoxen = getRichtigBoxen();
            for (int i = 0; i < antwortFelder.length; i++) {
                antwortFelder[i].setText("");
                richtigBoxen[i].setSelected(false);
            }
            
            // *** NEU: Bei neuer Frage (q == null) Thema-Feld editierbar machen ***
            if (!readonlyMode && !quizMode) {
                getThemaFeld().setEditable(true);
            }
            return;
        }

        // Thema setzen (aus persistence-Klasse!)
        getThemaFeld().setText(q.getThemeTitle() != null ? q.getThemeTitle() : "");
        getTitelFeld().setText(q.getTitle() != null ? q.getTitle() : "");
        getFrageFeld().setText(q.getText() != null ? q.getText() : "");
        
        // *** NEU: Bei existierender Frage (q != null) Thema-Feld NICHT editierbar machen ***
        if (!readonlyMode && !quizMode) {
            getThemaFeld().setEditable(false);
            // Visuell hervorheben, dass das Feld nicht editierbar ist
            getThemaFeld().setBackground(new Color(240, 240, 240));
        }
        
        // Antworten setzen (aus persistence-Klasse!)
        List<Answer> antworten = q.getAnswers();
        JTextField[] antwortFelder = getAntwortFelder();
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        for (int i = 0; i < antwortFelder.length; i++) {
            if (antworten != null && i < antworten.size()) {
                antwortFelder[i].setText(antworten.get(i).getText());
                // *** WICHTIG: Im Quiz-Modus Checkboxen NICHT setzen! ***
                if (quizMode) {
                    richtigBoxen[i].setSelected(false); // Immer false im Quiz-Modus
                } else {
                    richtigBoxen[i].setSelected(antworten.get(i).isCorrect());
                }
            } else {
                antwortFelder[i].setText("");
                richtigBoxen[i].setSelected(false);
            }
        }
    }

    
    /**
     * Spezielle Methode für Quiz: Lädt Frage ohne richtige Antworten anzuzeigen.
     * @param q Die Frage zum Anzeigen
     */
    public void fillWithDataForQuiz(Question q) {
        // Erst in Quiz-Modus setzen, dann Daten laden
        boolean originalQuizMode = this.quizMode;
        this.quizMode = true;
        
        fillWithData(q);
        
        // Quiz-Modus-Status zurücksetzen falls nötig
        this.quizMode = originalQuizMode;
        
        // Sicherstellen, dass alle Checkboxen leer sind
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        for (JCheckBox box : richtigBoxen) {
            box.setSelected(false);
        }
    }
    
    /**
     * Setzt das Panel in den readonly Modus für normale Anzeige.
     * @param readonly true für readonly Modus
     */
    public void setReadonlyMode(boolean readonly) {
        this.readonlyMode = readonly;
        this.quizMode = false;
        updateModeSettings();
    }
    
    /**
     * Setzt das Panel in den Quiz-Modus.
     * Textfelder sind readonly, aber Checkboxen bleiben anklickbar für Benutzer-Antworten.
     * @param quizMode true für Quiz-Modus
     */
    public void setQuizMode(boolean quizMode) {
        this.quizMode = quizMode;
        this.readonlyMode = quizMode; // Textfelder auch readonly
        updateModeSettings();
    }
    
    /**
     * Aktualisiert die UI-Einstellungen basierend auf dem aktuellen Modus.
     */
    private void updateModeSettings() {
        // Alle Textfelder readonly setzen
        getThemaFeld().setEditable(!readonlyMode);
        getTitelFeld().setEditable(!readonlyMode);
        getFrageFeld().setEditable(!readonlyMode);
        
        JTextField[] antwortFelder = getAntwortFelder();
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        
        for (int i = 0; i < antwortFelder.length; i++) {
            antwortFelder[i].setEditable(!readonlyMode);
            
            // Checkboxen: Im Quiz-Modus anklickbar lassen, sonst readonly
            if (quizMode) {
                richtigBoxen[i].setEnabled(true); // Im Quiz-Modus immer anklickbar
            } else {
                richtigBoxen[i].setEnabled(!readonlyMode); // Normal: readonly bedeutet disabled
            }
        }
        
        if (readonlyMode) {
            // Im readonly/Quiz-Modus: Felder grau hinterlegen für bessere Erkennbarkeit
            Color readonlyColor = new Color(245, 245, 245);
            getThemaFeld().setBackground(readonlyColor);
            getTitelFeld().setBackground(readonlyColor);
            getFrageFeld().setBackground(readonlyColor);
            
            for (JTextField field : antwortFelder) {
                field.setBackground(readonlyColor);
            }
        } else {
            // Normal-Modus: Standard-Hintergrund
            getThemaFeld().setBackground(Color.WHITE);
            getTitelFeld().setBackground(Color.WHITE);
            getFrageFeld().setBackground(Color.WHITE);
            
            for (JTextField field : antwortFelder) {
                field.setBackground(Color.WHITE);
            }
        }
    }
    
    /**
     * Hebt die richtige Antwort hervor (für Quiz-Modus).
     * @param correctIndex Index der richtigen Antwort
     * @param userIndex Index der Benutzer-Antwort (-1 wenn keine)
     */
    public void highlightCorrectAnswer(int correctIndex, int userIndex) {
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        JTextField[] antwortFelder = getAntwortFelder();
        
        for (int i = 0; i < richtigBoxen.length; i++) {
            if (i == correctIndex) {
                // Richtige Antwort grün hervorheben
                antwortFelder[i].setBackground(Color.GREEN);
                richtigBoxen[i].setBackground(Color.GREEN);
            } else if (i == userIndex && userIndex != correctIndex) {
                // Falsche Benutzer-Antwort rot hervorheben
                antwortFelder[i].setBackground(Color.RED);
                richtigBoxen[i].setBackground(Color.RED);
            } else {
                // Andere Antworten normal
                antwortFelder[i].setBackground(new Color(245, 245, 245));
                richtigBoxen[i].setBackground(null);
            }
        }
        
        repaint();
    }
    
    /**
     * Entfernt Hervorhebungen.
     */
    public void clearHighlight() {
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        JTextField[] antwortFelder = getAntwortFelder();
        
        Color readonlyColor = new Color(245, 245, 245);
        for (int i = 0; i < richtigBoxen.length; i++) {
            antwortFelder[i].setBackground(readonlyColor);
            richtigBoxen[i].setBackground(null);
        }
        
        repaint();
    }
    
    /**
     * Leert alle Checkboxen (für Quiz-Modus).
     */
    public void clearAllCheckboxes() {
        JCheckBox[] richtigBoxen = getRichtigBoxen();
        for (JCheckBox box : richtigBoxen) {
            box.setSelected(false);
        }
    }
    
    /**
     * Setzt eine Status-Meldung im Meldefenster.
     * @param message Die Meldung
     */
    public void setStatusMessage(String message) {
        antwortPanel.getMeldungLabel().setText(message != null ? message : "");
    }

    /** @return Feld für das Thema */
    public JTextField getThemaFeld() {
        return themaTitelFragePanel.getThemaFeld();
    }

    /** @return Feld für den Fragetitel */
    public JTextField getTitelFeld() {
        return themaTitelFragePanel.getTitelFeld();
    }

    /** @return TextArea für die eigentliche Frage */
    public JTextArea getFrageFeld() {
        return themaTitelFragePanel.getFrageFeld();
    }

    /** @return Array der Antwort-Textfelder */
    public JTextField[] getAntwortFelder() {
        return antwortPanel.getAntwortFelder();
    }

    /** @return Array der Checkboxen, ob Antwort richtig */
    public JCheckBox[] getRichtigBoxen() {
        return antwortPanel.getRichtigBoxen();
    }
    
    /** @return Ist im readonly Modus */
    public boolean isReadonlyMode() {
        return readonlyMode;
    }
    
    /** @return Ist im Quiz-Modus */
    public boolean isQuizMode() {
        return quizMode;
    }
}

