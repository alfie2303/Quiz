package gui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel zur Anzeige und Eingabe von Informationen zu einem Thema.
 * Enthält Überschrift, Titel-Eingabefeld, ein größeres Textfeld für zusätzliche Infos und ein Meldefenster.
 */
public class ThemaInfoPanel extends JPanel {

	
	
	/**Breite der Textfelder*/
	private static final int TEXTFIELD_WIDTH = 340;
	/**Höhe des Textbereichs für die Frage oder zusätzliche Informationen*/
	private static final int FRAGE_AREA_HEIGHT = 150;
	/**Panel, das die Informationskomponenten gruppiert (z.B. Titel und Info-Felder).*/
	private JPanel infoPanel;
	/**Label für die Überschrift oder den Titelbereich des Panels.
	 * (Anmerkung: "title" und "titelLabel" sind unterschiedlich benannt – vermutlich einer der beiden ist Überschrift.)
	 */
	private JLabel title;
	/**
	 * Label für das Titelfeld, meistens mit dem Text "Titel:".*/
	private JLabel titelLabel;
	/**Textfeld zur Eingabe des Titels eines Themas oder eines anderen Elements.*/
	private JTextField titelFeld;
	/**Label für das Info-Feld, typischerweise mit dem Text "Information:"*/
	private JLabel infoLabel;
	/**Textbereich (TextArea) zur Eingabe oder Anzeige von ausführlichen Informationen.*/
	private JTextArea infoArea;
	/**
	 * ScrollPane, das das InfoArea umgibt und Scrollen bei viel Text ermöglicht.
	 * (Hinweis: Der Name "ueberschriftLabel" scheint ungewöhnlich – vermutlich ScrollPane für infoArea.)
	 */
	private JScrollPane ueberschriftLabel;
	/**
	 * Label zur Anzeige von Meldungen, Hinweisen oder Validierungsnachrichten.
	 */
	private JLabel meldungLabel;


	/**
     * Erzeugt das Info-Panel für Thema, setzt Layout und Dimensionen.
     */
	public ThemaInfoPanel() {
		setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
		setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
		setAlignmentX(Component.LEFT_ALIGNMENT);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		// setOpaque(false);

		Dimension labelSize = new Dimension(GuiConstants.LABEL_WIDTH, GuiConstants.LABEL_HEIGHT);
		Dimension textfieldSize = new Dimension(TEXTFIELD_WIDTH, GuiConstants.TEXTAREA_HEIGHT);

		// 1. Überschrift

		infoPanel = new JPanel();
		infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.X_AXIS));
		infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		infoPanel.setOpaque(false);

		titelLabel = new JLabel("Neues Thema");
		setFixedSize(titelLabel, labelSize);
		titelLabel.setAlignmentY(Component.CENTER_ALIGNMENT);


		add(Box.createVerticalGlue());
	}

	/**
     * Setzt Preferred, Minimum und Maximum Size eines Components auf dieselbe Größe.
     * @param comp Component zum Anpassen
     * @param size Einheitliche Größe
     */
	private void setFixedSize(JComponent comp, Dimension size) {
		comp.setPreferredSize(size);
		comp.setMinimumSize(size);
		comp.setMaximumSize(size);
	}

}
