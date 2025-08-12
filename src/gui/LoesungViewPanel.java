package gui;

import java.awt.Component;
import java.awt.Dimension;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Panel zur Anzeige einer Musterlösung und zur Rückkehr zur Fragenliste.
 */
public class LoesungViewPanel extends JPanel {

	
    /** Schnittstelle für Elternpanel-Interaktion */
    private QuizPanelDelegator delegator;
    /** Button zur Rückkehr zur Fragenliste. */
    private JButton btnLoesungViewAnzeigen;
    /** Infobereich für die Musterlösung. */
    private JTextArea infoTextArea;

    /**
     * Erzeugt das Panel für die Lösungansicht.
     */
    public LoesungViewPanel() {
        setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_SMALL));

        btnLoesungViewAnzeigen = new JButton("Zurück zur Fragenliste");
        btnLoesungViewAnzeigen.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(btnLoesungViewAnzeigen);

        // Delegator-Button-Listeners
        btnLoesungViewAnzeigen.addActionListener(e -> {
            if (delegator != null) {
                delegator.zeigeFragenPanel();
            }
        });

        add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_MEDIUM));

        infoTextArea = new JTextArea();
        infoTextArea.setPreferredSize(new Dimension(GuiConstants.TEXTAREA_WIDTH, GuiConstants.TEXTAREA_HEIGHT));
        infoTextArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoTextArea.setEditable(false); // Nur Anzeige
        add(infoTextArea);

        add(Box.createVerticalGlue());
    }

    /**
     * Setzt den Delegator, an den Panel-Events weitergeleitet werden.
     * @param delegator Delegator für Panel-Interaktion
     */
    public void setDelegator(QuizPanelDelegator delegator) {
        this.delegator = delegator;
    }

    /**
     * Zeigt einen übergebenen Lösungstext an.
     * @param text Der Text zur Anzeige
     */
    public void showLoesung(String text) {
        infoTextArea.setText(text);
    }
}



