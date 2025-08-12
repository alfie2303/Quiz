package gui;

import javax.swing.*;
import java.awt.*;

import persistence.serilization.Answer;
import persistence.serilization.Question;

import java.util.List;

/**
 * Panel zur Bearbeitung einer Einzel-Quizfrage, inklusive Titel, Text und Antworten.
 * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
 */
public class QuestionPanel extends JPanel {

    /** Panel für Thema, Titel und Fragetext */
    private ThemaTitelFragePanel themaTitelFragePanel;

    /** Panel für Antwortoptionen */
    private AntwortPanel antwortPanel;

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
            return;
        }

        // Thema setzen (aus persistence-Klasse!)
        getThemaFeld().setText(q.getThemeTitle() != null ? q.getThemeTitle() : "");
        getTitelFeld().setText(q.getTitle() != null ? q.getTitle() : "");
        getFrageFeld().setText(q.getText() != null ? q.getText() : "");

        // Antworten setzen (aus persistence-Klasse!)
        List<Answer> antworten = q.getAnswers();
        JTextField[] antwortFelder = getAntwortFelder();
        JCheckBox[] richtigBoxen = getRichtigBoxen();

        for (int i = 0; i < antwortFelder.length; i++) {
            if (antworten != null && i < antworten.size()) {
                antwortFelder[i].setText(antworten.get(i).getText());
                richtigBoxen[i].setSelected(antworten.get(i).isCorrect());
            } else {
                antwortFelder[i].setText("");
                richtigBoxen[i].setSelected(false);
            }
        }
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
}
