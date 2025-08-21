//package gui;
//
//import javax.swing.*;
//
//import persistence.serilization.Question;
//import persistence.serilization.Thema;
//
//import java.awt.*;
//import java.util.List;
//
///**
// * Zeigt eine Liste von Quizfragen sortiert nach ausgewähltem Thema.
// * Ermöglicht Auswahl eines Themas und einer Frage.
// * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
// */
//public class QListPanel extends JPanel {
//
//    /** Label für die Themenauswahl */
//    private JLabel comboLabel;
//    
//    /** Drop-Down zur Auswahl des Themas */
//    private JComboBox<String> themaComboBox;
//    
//    /** Label für die Fragen-Liste */
//    private JLabel listLabel;
//    
//    /** JList, die die Titeln der Fragen anzeigt */
//    private JList<String> fragenListe;
//    
//    /** ScrollPane für die Fragenliste */
//    private JScrollPane scrollPane;
//    
//    /** Modell der Fragenliste */
//    private DefaultListModel<String> fragenListModel;
//    
//    /** Interne Referenz auf die gelisteten Fragen-Objekte */
//    private List<Question> questions;
//    
//    /** Referenz auf den Delegator zur Kommunikation mit Parent */
//    private QuizPanelDelegator delegator;
//
//    /**
//     * Erzeugt das QListPanel, initialisiert und richtet Layout/Listener ein.
//     */
//    public QListPanel() {
//        setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
//        setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
//        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
//
//        add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_SMALL));
//
//        comboLabel = new JLabel("Thema auswählen:");
//        comboLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//        add(comboLabel);
//
//        themaComboBox = new JComboBox<>();
//        themaComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, GuiConstants.COMBOBOX_HEIGHT));
//        themaComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
//        add(themaComboBox);
//
//        add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_MEDIUM));
//
//        listLabel = new JLabel("Fragen-Liste:");
//        listLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
//        add(listLabel);
//
//        fragenListModel = new DefaultListModel<>();
//        fragenListe = new JList<>(fragenListModel);
//        fragenListe.setVisibleRowCount(8);
//        fragenListe.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        scrollPane = new JScrollPane(fragenListe);
//        scrollPane.setPreferredSize(new Dimension(GuiConstants.SCROLLPANE_WIDTH, GuiConstants.SCROLLPANE_HEIGHT));
//        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
//        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
//
//        add(scrollPane);
//        add(Box.createVerticalGlue());
//
//        // Delegator-Lambda für Combobox
//        themaComboBox.addActionListener(e -> {
//            if (delegator != null) {
//                delegator.themaauswahl();
//            }
//        });
//
//        // Delegator-Lambda für Listen-Auswahl
//        fragenListe.addListSelectionListener(e -> {
//            if (!e.getValueIsAdjusting()) {
//                if (delegator != null) {
//                    delegator.frageauswahl();
//                }
//            }
//        });
//    }
//
//    /**
//     * Legt den Delegator für Callback-Events fest.
//     * @param delegator Delegator-Referenz
//     */
//    public void setDelegator(QuizPanelDelegator delegator) {
//        this.delegator = delegator;
//    }
//
//    /**
//     * Füllt die Themenauswahl-Box und setzt Fragen auf erstes Thema.
//     * @param themen Liste der Themen
//     */
//    public void setThemen(List<Thema> themen) {
//        themaComboBox.removeAllItems();
//        if(themen != null) {
//            for (Thema thema : themen) {
//                themaComboBox.addItem(thema.getTitle());
//            }
//            
//            if (!themen.isEmpty()) {
//                themaComboBox.setSelectedIndex(0);
//                setFragen(themen.get(0).getQuestions());
//            }
//        }
//    }
//
//    /**
//     * Füllt die Fragen-Liste mit Fragen eines Themas.
//     * @param fragen Fragen-Liste
//     */
//    public void setFragen(List<Question> fragen) {
//        fragenListModel.clear();
//        questions = fragen;
//        
//        if (fragen != null) {
//            for (Question q : fragen) {
//                fragenListModel.addElement(q.getTitle());
//            }
//        }
//    }
//
//    /**
//     * Liefert das aktuell ausgewählte Question-Objekt.
//     * @return ausgewählte Frage oder {@code null}
//     */
//    public Question getSelectedQuestion() {
//        int idx = fragenListe.getSelectedIndex();
//        if (questions != null && idx >= 0 && idx < questions.size()) {
//            return questions.get(idx);
//        }
//        return null;
//    }
//
//    /**
//     * Wählt in der Liste eine bestimmte Question aus und scrollt zu ihr.
//     * @param selectedQ Die auszuwählende Frage
//     */
//    public void setSelectedQuestion(Question selectedQ) {
//        if (questions != null && selectedQ != null) {
//            for (int i = 0; i < questions.size(); i++) {
//                if (questions.get(i) == selectedQ || questions.get(i).equals(selectedQ)) {
//                    fragenListe.setSelectedIndex(i);
//                    fragenListe.ensureIndexIsVisible(i);
//                    break;
//                }
//            }
//        }
//    }
//
//    /**
//     * Liefert die ComboBox zur Themenauswahl.
//     * @return Themen-ComboBox
//     */
//    public JComboBox<String> getThemaComboBox() {
//        return themaComboBox;
//    }
//}

package gui;

import javax.swing.*;
import persistence.serilization.Question;
import persistence.serilization.Thema;
import java.awt.*;
import java.util.List;

/**
 * Zeigt eine Liste von Quizfragen sortiert nach ausgewähltem Thema.
 * Ermöglicht Auswahl eines Themas und einer Frage.
 * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
 */
public class QListPanel extends JPanel {

	/** Label für die Themenauswahl */
	private JLabel comboLabel;

	/** Drop-Down zur Auswahl des Themas */
	private JComboBox<String> themaComboBox;

	/** Label für die Fragen-Liste */
	private JLabel listLabel;

	/** JList, die die Titeln der Fragen anzeigt */
	private JList<String> fragenListe;

	/** ScrollPane für die Fragenliste */
	private JScrollPane scrollPane;

	/** Modell der Fragenliste */
	private DefaultListModel<String> fragenListModel;

	/** Interne Referenz auf die gelisteten Fragen-Objekte */
	private List<Question> questions;

	/** Referenz auf den Delegator zur Kommunikation mit Parent */
	private QuizPanelDelegator delegator;

	/**
	 * Erzeugt das QListPanel, initialisiert und richtet Layout/Listener ein.
	 */
	public QListPanel() {
		setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
		setMaximumSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_SMALL));

		comboLabel = new JLabel("Thema auswählen:");
		comboLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(comboLabel);

		themaComboBox = new JComboBox<>();
		themaComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, GuiConstants.COMBOBOX_HEIGHT));
		themaComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(themaComboBox);

		add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_MEDIUM));

		listLabel = new JLabel("Fragen-Liste:");
		listLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(listLabel);

		fragenListModel = new DefaultListModel<>();
		fragenListe = new JList<>(fragenListModel);
		fragenListe.setVisibleRowCount(8);
		fragenListe.setAlignmentX(Component.LEFT_ALIGNMENT);

		scrollPane = new JScrollPane(fragenListe);
		scrollPane.setPreferredSize(new Dimension(GuiConstants.SCROLLPANE_WIDTH, GuiConstants.SCROLLPANE_HEIGHT));
		scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
		add(scrollPane);

		add(Box.createVerticalGlue());

		// Delegator-Lambda für Combobox
		themaComboBox.addActionListener(e -> {
			if (delegator != null) {
				delegator.themaauswahl();
			}
		});

		// Delegator-Lambda für Listen-Auswahl
		fragenListe.addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				if (delegator != null) {
					delegator.frageauswahl();
				}
			}
		});
	}

	/**
	 * Legt den Delegator für Callback-Events fest.
	 * @param delegator Delegator-Referenz
	 */
	public void setDelegator(QuizPanelDelegator delegator) {
		this.delegator = delegator;
	}

	/**
	 * Füllt die Themenauswahl-Box und setzt Fragen auf erstes Thema.
	 * @param themen Liste der Themen
	 */
	public void setThemen(List<Thema> themen) {
		themaComboBox.removeAllItems();
		if(themen != null) {
			for (Thema thema : themen) {
				themaComboBox.addItem(thema.getTitle());
			}

			if (!themen.isEmpty()) {
				themaComboBox.setSelectedIndex(0);
				setFragen(themen.get(0).getQuestions());
			}
		}
	}

	/**
	 * Füllt die Fragen-Liste mit Fragen eines Themas.
	 * @param fragen Fragen-Liste
	 */
	public void setFragen(List<Question> fragen) {
		fragenListModel.clear();
		questions = fragen;
		if (fragen != null) {
			for (Question q : fragen) {
				fragenListModel.addElement(q.getTitle());
			}
		}
	}

	/**
	 * Liefert das aktuell ausgewählte Question-Objekt.
	 * @return ausgewählte Frage oder {@code null}
	 */
	public Question getSelectedQuestion() {
		int idx = fragenListe.getSelectedIndex();
		if (questions != null && idx >= 0 && idx < questions.size()) {
			return questions.get(idx);
		}
		return null;
	}

	/**
	 * Wählt in der Liste eine bestimmte Question aus und scrollt zu ihr.
	 * @param selectedQ Die auszuwählende Frage
	 */
	public void setSelectedQuestion(Question selectedQ) {
		if (questions != null && selectedQ != null) {
			for (int i = 0; i < questions.size(); i++) {
				if (questions.get(i) == selectedQ || questions.get(i).equals(selectedQ)) {
					fragenListe.setSelectedIndex(i);
					fragenListe.ensureIndexIsVisible(i);
					break;
				}
			}
		}
	}

	/**
	 * Hebt die Auswahl in der Fragenliste auf.
	 */
	public void clearSelection() {
		fragenListe.clearSelection();
	}

	/**
	 * Liefert die ComboBox zur Themenauswahl.
	 * @return Themen-ComboBox
	 */
	public JComboBox<String> getThemaComboBox() {
		return themaComboBox;
	}
}

