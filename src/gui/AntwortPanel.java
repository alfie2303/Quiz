package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Stellt die Antwort-Auswahl einer Quizfrage dar inklusive Auswahlfeld für Richtige Antwort und Meldefeld.
 */
public class AntwortPanel extends JPanel {
  
    /** Die Label für die Antwortoptionen. */
    private JLabel[] antwortLabels;
    /** Die Textfelder für die Antwortoptionen. */
    private JTextField[] antwortFelder;
    /** Checkboxen zum Markieren, ob die jeweilige Antwort richtig ist. */
    private JCheckBox[] richtigBoxen;
    /** Zeigt Meldungen an. */
    private JLabel meldungLabel;

    /**
     * Erstellt ein Panel mit den Feldern und Checkboxen für die Antworten sowie ein Meldefeld.
     */
    public AntwortPanel() {
        setPreferredSize(new Dimension(440, 240));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Header-Zeile
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel antwortwahlLabel = new JLabel("Mögliche Antwortwahl");
        antwortwahlLabel.setPreferredSize(new Dimension(150, 18));
        antwortwahlLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        headerPanel.add(antwortwahlLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(245, 0))); // Abstand bis "Richtig"

        JLabel richtigLabel = new JLabel("Richtig");
        richtigLabel.setHorizontalAlignment(JLabel.CENTER);
        richtigLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        headerPanel.add(richtigLabel);
        headerPanel.add(Box.createHorizontalGlue());

        add(headerPanel);
        add(Box.createVerticalStrut(10));

        antwortLabels = new JLabel[GuiConstants.ANZAHL_ANTWORTEN];
        antwortFelder = new JTextField[GuiConstants.ANZAHL_ANTWORTEN];
        richtigBoxen = new JCheckBox[GuiConstants.ANZAHL_ANTWORTEN];

        Dimension labelSize = new Dimension(GuiConstants.LABEL_WIDTH, GuiConstants.TEXTFIELD_HEIGHT);
        Dimension textFieldSize = new Dimension(GuiConstants.TEXTFIELD_WIDTH, GuiConstants.TEXTFIELD_HEIGHT);

        // Antwortzeilen
        for (int i = 0; i < GuiConstants.ANZAHL_ANTWORTEN; i++) {
            JPanel zeile = new JPanel();
            zeile.setLayout(new BoxLayout(zeile, BoxLayout.X_AXIS));
            zeile.setAlignmentX(Component.LEFT_ALIGNMENT);

            antwortLabels[i] = new JLabel("Antwort " + (i + 1) + ":");
            antwortLabels[i].setPreferredSize(labelSize);
            antwortLabels[i].setMinimumSize(labelSize);
            antwortLabels[i].setMaximumSize(labelSize);
            antwortLabels[i].setAlignmentY(Component.CENTER_ALIGNMENT);

            antwortFelder[i] = new JTextField();
            antwortFelder[i].setPreferredSize(textFieldSize);
            antwortFelder[i].setMaximumSize(textFieldSize);
            antwortFelder[i].setAlignmentY(Component.CENTER_ALIGNMENT);

            richtigBoxen[i] = new JCheckBox();
            richtigBoxen[i].setAlignmentY(Component.CENTER_ALIGNMENT);

            zeile.add(antwortLabels[i]);
            zeile.add(Box.createRigidArea(new Dimension(8, 0)));
            zeile.add(antwortFelder[i]);
            zeile.add(Box.createRigidArea(new Dimension(20, 0)));
            zeile.add(richtigBoxen[i]);
            zeile.add(Box.createHorizontalGlue());

            add(zeile);

            if (i < GuiConstants.ANZAHL_ANTWORTEN - 1) {
                add(Box.createVerticalStrut(10));
            }
        }

        add(Box.createVerticalStrut(40)); // Abstand zwischen Antwort und Meldefenster

        // Meldefenster Panel
        JPanel meldefensterPanel = new JPanel();
        meldefensterPanel.setLayout(new BoxLayout(meldefensterPanel, BoxLayout.X_AXIS));
        meldefensterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        meldefensterPanel.setPreferredSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + GuiConstants.TEXTFIELD_WIDTH, GuiConstants.MELDEFENSTER_HEIGHT));
        meldefensterPanel.setMaximumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + GuiConstants.TEXTFIELD_WIDTH + 20 + 20, GuiConstants.MELDEFENSTER_HEIGHT));
        meldefensterPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY, 1), "Meldefenster"));

        meldungLabel = new JLabel(" ", SwingConstants.LEFT);
        meldungLabel.setPreferredSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + GuiConstants.TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
        meldungLabel.setMinimumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + GuiConstants.TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
        meldungLabel.setMaximumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + GuiConstants.TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
        meldungLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        meldefensterPanel.add(Box.createRigidArea(new Dimension(4, 0)));
        meldefensterPanel.add(meldungLabel);
        meldefensterPanel.add(Box.createHorizontalGlue());

        add(meldefensterPanel);
        add(Box.createVerticalStrut(GuiConstants.MELDEFENSTER_MARGIN_BOTTOM));
        add(Box.createVerticalGlue());
    }
    /**
     * Setzt den Text im Antwortfeld einer gegebenen Position.
     * @param index Index des Feldes (0-basiert)
     * @param text Text, der gesetzt werden soll
     */
        public void setAntwortText(int index, String text) {
        if (index >= 0 && index < GuiConstants.ANZAHL_ANTWORTEN)
            antwortFelder[index].setText(text != null ? text : "");
    }
    
    /**
     * Legt fest, ob die Antwort an gegebener Position als richtig markiert ist.
     * @param index Index der Antwort
     * @param correct true, falls richtig
     */
        public void setCorrect(int index, boolean correct) {
        if (index >= 0 && index < GuiConstants.ANZAHL_ANTWORTEN)
            richtigBoxen[index].setSelected(correct);
    }

    /**
     * Setzt alle Felder und Auswahlboxen zurück.
     */
        public void clearAll() {
        for (int i = 0; i < GuiConstants.ANZAHL_ANTWORTEN; i++) {
            setAntwortText(i, "");
            setCorrect(i, false);
        }
    }

    /**
     * Liefert das Label, das für Meldungen verwendet werden kann.
     * @return JLabel für Meldungen.
     */
        public JLabel getMeldungLabel() {
        return meldungLabel;
    }
    
    /**
     * Gibt die Anzahl der Antwortfelder zurück.
     * @return Anzahl der Felder
     */
    public int getAnswerCount() {
        return GuiConstants.ANZAHL_ANTWORTEN;
    }
    
    /**
     * Gibt die Textfelder der Antworten zurück.
     * @return Array der Antwort-Textfelder
     */
    public JTextField[] getAntwortFelder() {
        return antwortFelder;
    }

    /**
     * Gibt die Checkboxen für die richtige Antwort zurück.
     * @return Array der richtigen Checkboxen
     */
     public JCheckBox[] getRichtigBoxen() {
        return richtigBoxen;
    }
}

