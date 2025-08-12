package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Panel zur Eingabe und Verwaltung von Quiz-Themen.
 * Umfasst Eingabefelder für Titel und Informationen sowie ein Meldefenster für Statusmeldungen.
 * Implementiert QuizThemeDelegator, kann aber deren Methoden bei Bedarf überschreiben.
 */
public class QuizThemenPanel extends JPanel implements QuizThemeDelegator {

	
	/**Breite der Textfelder und Textbereiche*/
	private static final int TEXTFIELD_WIDTH = 340;
	/**Panel für die Eingabe des Titels eines Themas.*/
	private JPanel titelPanel;
	/**Label für das TitelFeld*/
	private JLabel titelLabel;
	/**Textfeld zur Eingabe des Thementitels*/
	private JTextField titelFeld;
	/**Panel für das Eingabefeld/Textbereich der Zusatzinformation zum Thema.*/
	private JPanel infoPanel;
	/**Label für das InfoFeld*/
	private JLabel infoLabel;
	/**Textbereich zur Eingabe oder Anzeige zusätzlicher Informationen über das Thema.*/
	private JTextArea infoFeld;
	/**ScrollPane umschließt das Info-Textfeld und ermöglicht das Scrollen bei viel Text.*/
	private JScrollPane infoScroll;
	/** Label zur Anzeige von Meldungen und Hinweisen*/
	private JLabel meldungLabel;
	/**Überschrift des Panels*/
	private JLabel ueberschrift;
	/**
     * Erzeugt das Themen-Panel, richtet Layout, Überschrift, Eingabefelder für Titel und Info,
     * sowie ein Meldefenster ein.
     */
	public QuizThemenPanel() {
		setPreferredSize(new Dimension(450, 470));
		setMaximumSize(new Dimension(450, 470));
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		// Überschrift
		ueberschrift = new JLabel("Neues Thema");
		ueberschrift.setFont(ueberschrift.getFont().deriveFont(Font.PLAIN, 20f));
		ueberschrift.setAlignmentX(LEFT_ALIGNMENT);
		add(Box.createVerticalStrut(8));
		add(ueberschrift);
		add(Box.createVerticalStrut(14));

		// --- Zeile 1: Titel ---
		titelPanel = new JPanel();
		titelPanel.setLayout(new BoxLayout(titelPanel, BoxLayout.X_AXIS));
		titelPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		titelPanel.setOpaque(false);
		titelLabel = new JLabel("Titel:");
		setFixedSize(titelLabel, new Dimension(GuiConstants.LABEL_WIDTH, GuiConstants.LABEL_HEIGHT));
		titelLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
		titelFeld = new JTextField();
		titelFeld.setMaximumSize(new Dimension(TEXTFIELD_WIDTH, GuiConstants.TEXTFIELD_HEIGHT));
		titelFeld.setPreferredSize(new Dimension(TEXTFIELD_WIDTH, GuiConstants.TEXTFIELD_HEIGHT));
		titelFeld.setAlignmentY(Component.CENTER_ALIGNMENT);
		titelPanel.add(titelLabel);
		titelPanel.add(Box.createRigidArea(new Dimension(8, 0)));
		titelPanel.add(titelFeld);
		add(titelPanel);
		add(Box.createVerticalStrut(14));

		// --- Zeile 2: Info ---
		infoPanel = new JPanel();
		infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.X_AXIS));
		infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		infoPanel.setOpaque(false);
		infoLabel = new JLabel("Information:");
		setFixedSize(infoLabel, new Dimension(GuiConstants.LABEL_WIDTH, GuiConstants.LABEL_HEIGHT));
		infoLabel.setAlignmentY(Component.TOP_ALIGNMENT);
		infoFeld = new JTextArea();
		infoFeld.setLineWrap(true);
		infoFeld.setWrapStyleWord(true);
		infoScroll = new JScrollPane(infoFeld, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
				JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		infoScroll.setPreferredSize(new Dimension(GuiConstants.INFO_AREA_WIDTH, GuiConstants.INFO_AREA_HEIGHT));
		infoScroll.setMaximumSize(new Dimension(GuiConstants.INFO_AREA_WIDTH, GuiConstants.INFO_AREA_HEIGHT));
		infoScroll.setAlignmentY(Component.TOP_ALIGNMENT);
		infoPanel.add(infoLabel);
		infoPanel.add(Box.createRigidArea(new Dimension(8, 0)));
		infoPanel.add(infoScroll);
		add(infoPanel);
		add(Box.createVerticalStrut(12));

		JPanel meldefensterPanel = new JPanel();
		meldefensterPanel.setLayout(new BoxLayout(meldefensterPanel, BoxLayout.X_AXIS));
		meldefensterPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		meldefensterPanel.setPreferredSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + TEXTFIELD_WIDTH, GuiConstants.MELDEFENSTER_HEIGHT));
		meldefensterPanel.setMaximumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + TEXTFIELD_WIDTH, GuiConstants.MELDEFENSTER_HEIGHT));
		meldefensterPanel.setBorder(
				BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY, 1), "Meldefenster"));

		meldungLabel = new JLabel(" ", SwingConstants.LEFT);
		meldungLabel.setPreferredSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
		meldungLabel.setMinimumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
		meldungLabel.setMaximumSize(new Dimension(GuiConstants.LABEL_WIDTH + 8 + TEXTFIELD_WIDTH + 20, GuiConstants.MELDEFENSTER_HEIGHT));
		meldungLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

		meldefensterPanel.add(Box.createRigidArea(new Dimension(4, 0)));
		meldefensterPanel.add(meldungLabel);
		meldefensterPanel.add(Box.createHorizontalGlue());
		add(meldefensterPanel);
		add(Box.createVerticalStrut(GuiConstants.MELDEFENSTER_MARGIN_BOTTOM));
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
     * Setzt den Titeltext.
     * @param text Titel als String
     */
	public void setTitelText(String text) {
		titelFeld.setText(text != null ? text : "");
	}

	/**
     * Liefert den Titeltext zurück.
     * @return Titelstring
     */
	public String getTitelText() {
		return titelFeld.getText();
	}

	/**
     * Setzt den Informationstext zum Thema.
     * @param text Informationstext
     */
	public void setInfoText(String text) {
		infoFeld.setText(text != null ? text : "");
	}

	/**
     * Liefert den Informationstext zum Thema.
     * @return Info-Text
     */
	public String getInfoText() {
		return infoFeld.getText();
	}

	/**
     * Gibt das Textfeld für den Titel zurück.
     * @return JTextField für Titel
     */
	public JTextField getTitelFeld() {
		return titelFeld;
	}

	/**
     * Gibt das TextArea für den Informationstext zurück.
     * @return JTextArea für Info
     */
	public JTextArea getInfoFeld() {
		return infoFeld;
	}

	/**
     * Setzt eine Meldung im Meldefenster an.
     * @param meldung Text der Meldung
     */
	public void setMeldung(String meldung) {
		meldungLabel.setText(meldung != null ? meldung : "");
	}

	/**
     * Wird aufgerufen, wenn ein Thema gelöscht werden soll.
     * Optional: Überschreibung erfolgt typischerweise an höherer Stelle.
     * @param themeTitle Titel des zu löschenden Themas
     */
	@Override
	public void onThemeDeleted(String themeTitle) {
	}

	/**
     * Wird aufgerufen, wenn ein Thema gespeichert wird.
     * Optional: Überschreibung erfolgt typischerweise an höherer Stelle.
     * @param themeTitle Titel des Themas
     */
	@Override
	public void onThemeSave(String themeTitle) {
	}

	/**
     * Wird aufgerufen, um eine neue Frage zu einem Thema anzulegen.
     * Optional: Überschreibung erfolgt typischerweise an höherer Stelle.
     * @param themeTitle Titel des Themas
     */
	@Override
	public void onNewTheme(String themeTitle) {
	}
}
