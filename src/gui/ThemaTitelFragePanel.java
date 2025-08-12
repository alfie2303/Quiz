package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel zur Eingabe und Anzeige von Thema, Titel und Fragetext einer Quizfrage.
 * Besteht aus drei Zeilen: Thema (Label + TextField), Titel (Label + TextField) und Frage (Label + TextArea).
 */
public class ThemaTitelFragePanel extends JPanel {

	
    /** Breite für Textfelder */
    private static final int TEXTFIELD_WIDTH = 340;
    /** Höhe für das Frage-TextArea */
    private static final int FRAGE_AREA_HEIGHT = 150;
    /**Panel, das die Eingabe und Anzeige des Themas gruppiert.*/
    private JPanel themaPanel;
    /**Label für das Themenfeld, z.B. mit der Beschriftung "Thema:".*/
    private JLabel themaLabel;
    /**Textfeld zur Eingabe oder Anzeige des Themas.*/
    private JTextField themaField;
    /**Panel, das die Eingabe und Anzeige des Titels gruppiert.*/
    private JPanel titelPanel;
    /**Label für das Titelfeld, typischerweise mit der Beschriftung "Titel:".*/
    private JLabel titelLabel;
    /**Textfeld zur Eingabe oder Anzeige des Titels.*/
    private JTextField titelField;
    /**Panel, das die Eingabe und Anzeige der Frage gruppiert.*/
    private JPanel fragePanel;
    /**Label für das Fragetextfeld, z.B. mit der Beschriftung "Frage:".*/
    private JLabel frageLabel;
    /**Textbereich (TextArea) zur Eingabe oder Anzeige des Fragetexts.*/
    private JTextArea frageArea;
    /**
     * ScrollPane, die das Frage-TextArea umgibt und das Scrollen bei längeren Texten ermöglicht.
     */
    private JScrollPane frageScroll;

    /**
     * Erstellt das Panel mit den fachlichen Eingabefeldern für Thema, Titel und Frage,
     * richtet das Layout ein und definiert fixe Größen.
     */
    public ThemaTitelFragePanel() {
        setPreferredSize(new Dimension(450, 470));
        setMaximumSize(new Dimension(450, 470));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        Dimension labelSize = new Dimension(GuiConstants.LABEL_WIDTH, GuiConstants.LABEL_HEIGHT);
        Dimension textfieldSize = new Dimension(TEXTFIELD_WIDTH, GuiConstants.TEXTAREA_HEIGHT);

        // Zeile 1: Thema
        themaPanel = new JPanel();
        themaPanel.setLayout(new BoxLayout(themaPanel, BoxLayout.X_AXIS));
        themaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        themaPanel.setOpaque(false);

        themaLabel = new JLabel("Thema:");
        setFixedSize(themaLabel, labelSize);
        themaLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        themaField = new JTextField();
        themaField.setMaximumSize(textfieldSize);
        themaField.setPreferredSize(textfieldSize);
        themaField.setAlignmentY(Component.CENTER_ALIGNMENT);

        themaPanel.add(themaLabel);
        themaPanel.add(Box.createRigidArea(new Dimension(8, 0)));
        themaPanel.add(themaField);

        // Zeile 2: Titel
        titelPanel = new JPanel();
        titelPanel.setLayout(new BoxLayout(titelPanel, BoxLayout.X_AXIS));
        titelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titelPanel.setOpaque(false);

        titelLabel = new JLabel("Titel:");
        setFixedSize(titelLabel, labelSize);
        titelLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        titelField = new JTextField();
        titelField.setMaximumSize(textfieldSize);
        titelField.setPreferredSize(textfieldSize);
        titelField.setAlignmentY(Component.CENTER_ALIGNMENT);

        titelPanel.add(titelLabel);
        titelPanel.add(Box.createRigidArea(new Dimension(8, 0)));
        titelPanel.add(titelField);

        // Zeile 3: Frage
        fragePanel = new JPanel();
        fragePanel.setLayout(new BoxLayout(fragePanel, BoxLayout.X_AXIS));
        fragePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fragePanel.setOpaque(false);

        frageLabel = new JLabel("Frage:");
        setFixedSize(frageLabel, labelSize);
        frageLabel.setAlignmentY(Component.TOP_ALIGNMENT);

        frageArea = new JTextArea();
        frageArea.setLineWrap(true);
        frageArea.setWrapStyleWord(true);

        frageScroll = new JScrollPane(frageArea, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        frageScroll.setPreferredSize(new Dimension(TEXTFIELD_WIDTH, FRAGE_AREA_HEIGHT));
        frageScroll.setMaximumSize(new Dimension(TEXTFIELD_WIDTH, FRAGE_AREA_HEIGHT));
        frageScroll.setAlignmentY(Component.TOP_ALIGNMENT);

        fragePanel.add(frageLabel);
        fragePanel.add(Box.createRigidArea(new Dimension(8, 0)));
        fragePanel.add(frageScroll);

        // Aufbau der Komponente
        add(Box.createVerticalStrut(10));
        add(themaPanel);
        add(Box.createVerticalStrut(10));
        add(titelPanel);
        add(Box.createVerticalStrut(10));
        add(fragePanel);
        add(Box.createVerticalGlue());
    }

    /**
     * Setzt Preferred, Minimum und Maximum Size eines Components auf dieselbe Größe.
     * @param comp Zu setzendes Component
     * @param size Einheitliche Größe
     */
    private void setFixedSize(JComponent comp, Dimension size) {
        comp.setPreferredSize(size);
        comp.setMinimumSize(size);
        comp.setMaximumSize(size);
    }

    /**
     * Setzt den Text des Themen-Feldes.
     * @param text Text zum Setzen
     */
    public void setThemaText(String text) {
        themaField.setText(text != null ? text : "");
    }

    /**
     * Liefert den Text des Themen-Feldes zurück.
     * @return Thema als String
     */
    public String getThemaText() {
        return themaField.getText();
    }

    /**
     * Setzt den Text des Titel-Feldes.
     * @param text Text zum Setzen
     */
    public void setTitelText(String text) {
        titelField.setText(text != null ? text : "");
    }

    /**
     * Liefert den Text des Titel-Feldes zurück.
     * @return Titel als String
     */
    public String getTitelText() {
        return titelField.getText();
    }

    /**
     * Setzt den Text des Frage-TextArea.
     * @param text Text zum Setzen
     */
    public void setFrageText(String text) {
        frageArea.setText(text != null ? text : "");
    }

    /**
     * Liefert den Text des Frage-TextArea zurück.
     * @return Frage als String
     */
    public String getFrageText() {
        return frageArea.getText();
    }

    /**
     * Liefert das JTextField für das Thema.
     * @return Thema JTextField
     */
    public JTextField getThemaFeld() {
        return themaField;
    }

    /**
     * Liefert das JTextField für den Titel.
     * @return Titel JTextField
     */
    public JTextField getTitelFeld() {
        return titelField;
    }

    /**
     * Liefert das JTextArea für den Fragetext.
     * @return Frage JTextArea
     */
    public JTextArea getFrageFeld() {
        return frageArea;
    }
}

