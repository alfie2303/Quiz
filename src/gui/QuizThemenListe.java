package gui;

import javax.swing.*;

import persistence.serilization.Question;
import persistence.serilization.Thema;

import java.awt.*;
import java.util.List;

/**
 * Panel zur Anzeige einer Liste aller vorhandenen Themen.
 * Zeigt die Themen in einer JList an und unterstützt die Auswahl von Themen.
 * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
 */
public class QuizThemenListe extends JPanel {

    /**Label für Beschreibung der Themenliste.*/
    private JLabel themenLabel;

    /**Label für die Anzeige einer weiteren Themenbeschreibung oder Unterüberschrift.*/
    private JLabel themenListLabel;

    /**JList zur Anzeige der Themenamen als String-Liste.*/
    private JList<String> themenListe;

    /**ScrollPane, das die Themenliste umgibt und Scrollen ermöglicht.*/
    private JScrollPane scrollPane;

    /**DefaultListModel zur Verwaltung der Daten der `themenListe*/
    private DefaultListModel<String> themenListModel;

    /**Liste der Themen-Objekte, die dargestellt werden*/
    private List<Thema> themen;

    /**
     * Delegate-Schnittstelle zur Kommunikation mit dem übergeordneten Panel oder Controller,
     * um Benutzereingaben oder Ereignisse weiterzugeben.
     */
    private QuizPanelDelegator delegator;

    /**
     * Erstellt das Panel, richtet Layout und Komponenten ein und fügt Listener hinzu.
     */
    public QuizThemenListe() {
        setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        // Nur ein Label "Themen"
        themenLabel = new JLabel("Themen");
        themenLabel.setFont(themenLabel.getFont().deriveFont(Font.PLAIN, 20f));
        themenLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(Box.createVerticalStrut(8));
        add(themenLabel);
        add(Box.createVerticalStrut(14));

        themenListModel = new DefaultListModel<>();
        themenListe = new JList<>(themenListModel);
        themenListe.setVisibleRowCount(8);
        themenListe.setAlignmentX(Component.LEFT_ALIGNMENT);

        scrollPane = new JScrollPane(themenListe);
        scrollPane.setPreferredSize(new Dimension(GuiConstants.SCROLLPANE_WIDTH, GuiConstants.SCROLLPANE_HEIGHT));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(scrollPane);
        add(Box.createVerticalGlue());

        // Delegator-Lambda für Listen-Auswahl
        themenListe.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                if (delegator != null) {
                    delegator.frageauswahl();
                }
            }
        });
    }

    /**
     * Setzt den Delegator für Callback-Events.
     * @param delegator Delegator-Referenz
     */
    public void setDelegator(QuizPanelDelegator delegator) {
        this.delegator = delegator;
    }

    /**
     * Setzt die Liste der Themen und aktualisiert die Anzeige.
     * @param themen Liste der Themen
     */
    public void setThemen(List<Thema> themen) {
        this.themen = themen;
        themenListModel.clear();

        if (themen != null) {
            for (Thema t : themen) {
                themenListModel.addElement(t.getTitle());
            }
        }
    }

    /**
     * Liefert das aktuell ausgewählte Thema-Objekt.
     * @return Ausgewähltes Thema oder null
     */
    public Thema getSelectedThema() {
        int idx = themenListe.getSelectedIndex();
        if (themen != null && idx >= 0 && idx < themen.size()) {
            return themen.get(idx);
        }
        return null;
    }

    /**
     * Liefert die aktuell selektierte Frage, die zum ausgewählten Thema gehört (erste Frage).
     * @return Erste Frage des ausgewählten Themas oder null
     */
    public Question getSelectedQuestion() {
        Thema selectedThema = getSelectedThema();
        if (selectedThema != null && !selectedThema.getQuestions().isEmpty()) {
            // Ggf. das erste Thema nehmen, wenn keine spezifische Frage
            return selectedThema.getQuestions().get(0);
        }
        return null;
    }

    /**
     * Wählt das angegebene Thema in der Liste aus und sorgt für Sichtbarkeit.
     * @param selectedT Zu selektierendes Thema
     */
    public void setSelectedThema(Thema selectedT) {
        if (themen != null && selectedT != null) {
            for (int i = 0; i < themen.size(); i++) {
                if (themen.get(i) == selectedT || themen.get(i).equals(selectedT)) {
                    themenListe.setSelectedIndex(i);
                    themenListe.ensureIndexIsVisible(i);
                    break;
                }
            }
        }
    }

    /**
     * Wählt das Thema mit dem angegebenen Titel aus.
     * @param themaTitle Titel des zu selektierenden Themas
     */
    public void setSelectedThemaByTitle(String themaTitle) {
        if (themen != null && themaTitle != null) {
            for (int i = 0; i < themen.size(); i++) {
                if (themen.get(i).getTitle().equals(themaTitle)) {
                    themenListe.setSelectedIndex(i);
                    themenListe.ensureIndexIsVisible(i);
                    System.out.println("Thema in Liste ausgewählt: " + themaTitle);
                    break;
                }
            }
        }
    }

    /**
     * Gibt {@code null} zurück, da es keine ComboBox für Themen gibt.
     * Diese Methode dient nur zur Kompatibilität mit älteren Klassen.
     * @return Immer null
     */
    public JComboBox getThemaComboBox() { 
        return null; 
    }
}
