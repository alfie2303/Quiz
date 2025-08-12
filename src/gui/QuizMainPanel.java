package gui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

import persistence.serilization.Answer;
import persistence.serilization.Question;
// *** NUR NOCH PERSISTENCE-IMPORTS! ***
import persistence.serilization.QuizDataManager;
import persistence.serilization.Thema;

/**
 * Zentrales Hauptpanel des Quiz-Frage-Editors: steuert Tabs, Delegierung und Listen.
 * VERWENDET KEINE QUIZLOGIC MEHR - nur noch persistence-Ebene!
 */
public class QuizMainPanel extends JPanel implements QuizPanelDelegator, QuizThemeDelegator {

    /** Liste aller Themen */
    private ArrayList<Thema> themen;

    /** Panel für Fragen-Eingabe */
    private QuestionPanel questionPanel;

    /** Panel für Themen-Verwaltung */
    private QuizThemenPanel quizThemenPanel;

    /** Panel für Fragen-Liste */
    private QListPanel qListPanelFragen;

    /** Panel für Themen-Liste */
    private QListPanel qListPanelThemen;

    /** Gemeinsames ButtonPanel unterhalb */
    private ButtonPanel buttonPanel;

    /** Themen-Liste Panel für Quizthemen-Tab */
    private QuizThemenListe quizThemenListe;

    /** TabbedPane für Umschaltung zwischen Themen- und Fragen-Tab */
    private final JTabbedPane tabbedPane = new JTabbedPane();

    /**
     * Konstruiert das Hauptpanel und alle Unterbestandteile.
     */
    public QuizMainPanel() {
        super();
        initData();
        initComponents();
        initLayout();
        selectStartQuestion();

        // Listener zum Button-Update beim Tabwechsel
        tabbedPane.addChangeListener(e -> updateButtonPanel());
        updateButtonPanel(); // Initial setzen
    }

    /**
     * Initialisiert die Daten für die Themenliste.
     * LÄDT NUR NOCH ECHTE GESPEICHERTE PERSISTENCE-DATEN!
     */
//    private void initData() {
//        System.out.println("Initialisiere Daten - nur echte gespeicherte persistence-Daten werden geladen");
//        
//        QuizDataManager dataManager = new QuizDataManager();
//        ArrayList<Thema> gespeicherteThemen = dataManager.getAllThemes();
//        
//        if (gespeicherteThemen != null && !gespeicherteThemen.isEmpty()) {
//            themen = gespeicherteThemen;
//            System.out.println("Geladene echte Themen: " + themen.size());
//        } else {
//            // *** LEER STARTEN - KEINE TESTDATEN! ***
//            themen = new ArrayList<>(dataManager);
//            System.out.println("Keine gespeicherten Themen gefunden - starte mit leerer Liste");
//        }
//    }
    
    private void initData() {
        System.out.println("Programmstart: Lade gespeicherte Themen aus Dateien...");
        
        try {
            QuizDataManager dataManager = new QuizDataManager();
            ArrayList<Thema> gespeicherteThemen = dataManager.getAllThemes();
            
            if (gespeicherteThemen != null && !gespeicherteThemen.isEmpty()) {
                themen = gespeicherteThemen;
                System.out.println("Beim Start geladene Themen: " + themen.size());
                
                // Debug: Themen-Titel ausgeben
                for (Thema t : themen) {
                    System.out.println("- Geladenes Thema: " + t.getTitle() + " mit " + t.getQuestions().size() + " Fragen");
                }
            } else {
                // *** LEER STARTEN WENN KEINE DATEN VORHANDEN ***
                themen = new ArrayList<>();
                System.out.println("Keine gespeicherten Themen beim Start gefunden - starte mit leerer Liste");
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Laden der Themen beim Start: " + e.getMessage());
            e.printStackTrace();
            themen = new ArrayList<>();
        }
    }

    /**
     * Initialisiert die UI-Komponenten des Panels.
     */
    private void initComponents() {
        questionPanel = new QuestionPanel();
        quizThemenPanel = new QuizThemenPanel();
        qListPanelFragen = new QListPanel();
        qListPanelThemen = new QListPanel();
        quizThemenListe = new QuizThemenListe();
        buttonPanel = new ButtonPanel();

        qListPanelFragen.setDelegator(this);
        qListPanelThemen.setDelegator(this);
        quizThemenListe.setDelegator(this);
        
        qListPanelFragen.setThemen(themen);
        qListPanelThemen.setThemen(themen);
        quizThemenListe.setThemen(themen);
    }

    /**
     * Initialisiert das Layout des gesamten Panels samt Tabs und ButtonLeiste.
     */
    private void initLayout() {
        setLayout(new BorderLayout());

        JPanel tabThemenPanel = new JPanel();
        tabThemenPanel.setLayout(new BoxLayout(tabThemenPanel, BoxLayout.X_AXIS));
        tabThemenPanel.add(quizThemenPanel);
        tabThemenPanel.add(Box.createHorizontalStrut(18));
        tabThemenPanel.add(quizThemenListe);

        JPanel tabFragenPanel = new JPanel();
        tabFragenPanel.setLayout(new BoxLayout(tabFragenPanel, BoxLayout.X_AXIS));
        tabFragenPanel.add(questionPanel);
        tabFragenPanel.add(Box.createHorizontalStrut(18));
        tabFragenPanel.add(qListPanelFragen);

        tabbedPane.addTab("Quizthemen", tabThemenPanel);
        tabbedPane.addTab("Quizfragen", tabFragenPanel);

        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Wählt initial eine Startfrage zum Anzeigen aus.
     */
    private void selectStartQuestion() {
        if (themen != null && !themen.isEmpty() && !themen.get(0).getQuestions().isEmpty()) {
            qListPanelFragen.setSelectedQuestion(themen.get(0).getQuestions().get(0));
            questionPanel.fillWithData(themen.get(0).getQuestions().get(0));
        }
    }

    /**
     * Gibt die Liste aller Themen zurück.
     * @return ArrayList mit allen Themen
     */
    public ArrayList<Thema> getThemen() {
        return themen;
    }

    // === Delegator-Methoden ===

    @Override
    public void themaauswahl() {
        int tab = tabbedPane.getSelectedIndex();
        QListPanel activeQList;
        if (tab == 0) {
            activeQList = qListPanelThemen;
        } else {
            activeQList = qListPanelFragen;
        }

        int idx = activeQList.getThemaComboBox().getSelectedIndex();
        List<Thema> alleThemen = getThemen();
        if (alleThemen != null && idx >= 0 && idx < alleThemen.size()) {
            List<Question> fragen = alleThemen.get(idx).getQuestions();
            activeQList.setFragen(fragen);
            if (fragen != null && !fragen.isEmpty()) {
                activeQList.setSelectedQuestion(fragen.get(0));
                if (tab == 1) {
                    questionPanel.fillWithData(fragen.get(0));
                }
            }
        } else {
            if (tab == 1) {
                questionPanel.fillWithData(null);
            }
        }
    }

    @Override
    public void frageauswahl() {
        int tab = tabbedPane.getSelectedIndex();
        if (tab == 1) {
            Question selected = qListPanelFragen.getSelectedQuestion();
            if (selected != null) {
                questionPanel.fillWithData(selected);
            }
        }
    }

    @Override
    public void loesungAnzeigen() {
        JOptionPane.showMessageDialog(this, "Antwort anzeigen – Funktion ggf. noch zu implementieren.");
    }

    @Override
    public void zeigeFragenPanel() {
        // Möglicherweise für später, kann leer bleiben
    }

    /**
     * Speichert die aktuelle Frage aus dem QuestionPanel.
     * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
     */
    @Override
    public void antwortSpeichern() {
        try {
            // Daten aus dem UI sammeln
            Question question = createQuestionFromUI();
            
            if (question == null) {
                JOptionPane.showMessageDialog(this, "Fehler: Keine gültigen Daten zum Speichern.");
                return;
            }
            
            // Thema-Titel für spätere Auswahl merken
            String gespeichertesThema = question.getThemeTitle();
            System.out.println("Speichere echte GUI-Frage zu Thema: " + gespeichertesThema);
            
            // Speichern über QuizDataManager
            QuizDataManager dataManager = new QuizDataManager();
            String result = dataManager.saveQuestion(question);
            
            if (result == null) {
                JOptionPane.showMessageDialog(this, "Frage erfolgreich gespeichert!");
                
                // Kurze Pause für Datei-System
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                // Themen aus Dateien neu laden
                reloadThemenFromFiles();
                
                // Das gespeicherte Thema auswählen
                selectThemaInLists(gespeichertesThema);
                
            } else {
                JOptionPane.showMessageDialog(this, "Fehler beim Speichern: " + result);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unerwarteter Fehler: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Erstellt ein Question-Objekt aus den UI-Eingaben
     * VERWENDET NUR NOCH PERSISTENCE-KLASSEN!
     */
    private Question createQuestionFromUI() {
        // Validierung
        String titelText = questionPanel.getTitelFeld().getText().trim();
        String frageText = questionPanel.getFrageFeld().getText().trim();
        String themaText = questionPanel.getThemaFeld().getText().trim();
        
        if (titelText.isEmpty() || frageText.isEmpty() || themaText.isEmpty()) {
            return null;
        }
        
        // Question erstellen (persistence-Klasse!)
        Question question = new Question();
        question.setTitle(titelText);
        question.setText(frageText);
        question.setThemeTitle(themaText);
        
        // Antworten sammeln
        JTextField[] antwortFelder = questionPanel.getAntwortFelder();
        JCheckBox[] richtigBoxen = questionPanel.getRichtigBoxen();
        List<Answer> answers = new ArrayList<>();
        
        for (int i = 0; i < antwortFelder.length; i++) {
            String antwortText = antwortFelder[i].getText().trim();
            if (!antwortText.isEmpty()) {
                boolean isCorrect = richtigBoxen[i].isSelected();
                answers.add(new Answer(antwortText, isCorrect)); // persistence-Klasse!
            }
        }
        
        question.setAnswers(answers);
        
        return question;
    }

    /**
     * Lädt alle gespeicherten Themen aus den Dateien neu und aktualisiert die Listen
     * KEINE TESTDATEN MEHR!
     */
    private void reloadThemenFromFiles() {
        try {
            System.out.println("Lade NUR echte persistence-Themen aus Dateien neu...");
            
            QuizDataManager dataManager = new QuizDataManager();
            ArrayList<Thema> gespeicherteThemen = dataManager.getAllThemes();
            
            if (gespeicherteThemen != null && !gespeicherteThemen.isEmpty()) {
                System.out.println("Gefundene echte gespeicherte Themen: " + gespeicherteThemen.size());
                themen = gespeicherteThemen;
            } else {
                System.out.println("Keine gespeicherten Themen gefunden - leere Liste");
                themen = new ArrayList<>();
            }
            
            System.out.println("Aktualisiere Listen mit " + themen.size() + " echten Themen");
            
            // Listen aktualisieren
            refreshThemenListen();
            
        } catch (Exception e) {
            System.err.println("Fehler beim Laden der Themen aus Dateien: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Wählt das angegebene Thema in allen Listen aus
     */
    private void selectThemaInLists(String themaTitle) {
        if (themaTitle == null || themaTitle.isEmpty()) {
            return;
        }
        
        try {
            System.out.println("Wähle Thema aus: " + themaTitle);
            
            for (int i = 0; i < themen.size(); i++) {
                if (themen.get(i).getTitle().equals(themaTitle)) {
                    System.out.println("Thema gefunden an Index: " + i);
                    if (qListPanelFragen.getThemaComboBox() != null) {
                        qListPanelFragen.getThemaComboBox().setSelectedIndex(i);
                    }
                    if (qListPanelThemen.getThemaComboBox() != null) {
                        qListPanelThemen.getThemaComboBox().setSelectedIndex(i);
                    }
                    
                    quizThemenListe.setSelectedThemaByTitle(themaTitle);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Fehler beim Auswählen des Themas: " + e.getMessage());
        }
    }

    /**
     * Aktualisiert die Themen-Listen nach dem Speichern
     */
    private void refreshThemenListen() {
        System.out.println("Aktualisiere alle Listen...");
        qListPanelFragen.setThemen(themen);
        qListPanelThemen.setThemen(themen);
        quizThemenListe.setThemen(themen);
        
        // UI-Update erzwingen
        SwingUtilities.invokeLater(() -> {
            qListPanelFragen.revalidate();
            qListPanelFragen.repaint();
            qListPanelThemen.revalidate();
            qListPanelThemen.repaint();
            quizThemenListe.revalidate();
            quizThemenListe.repaint();
        });
    }

    @Override
    public void naechsteFrage() {
        JOptionPane.showMessageDialog(this, "Nächste Frage – Funktion ggf. noch zu implementieren.");
    }

    @Override
    public void onThemeDeleted(String themeTitle) {
        System.out.println("Thema löschen wurde geklickt: " + themeTitle);
        JOptionPane.showMessageDialog(this, "Thema löschen – Funktion ggf. noch zu implementieren.");
    }

    @Override
    public void onThemeSave(String themeTitle) {
        System.out.println("Thema speichern wurde geklickt: " + themeTitle);
        JOptionPane.showMessageDialog(this, "Thema speichern – Funktion ggf. noch zu implementieren.");
    }

    @Override
    public void onNewTheme(String themeTitle) {
        System.out.println("Neue Frage zu Thema wurde geklickt: " + themeTitle);
        JOptionPane.showMessageDialog(this, "Neue Frage zum Thema – Funktion ggf. noch zu implementieren.");
    }

    private void updateButtonPanel() {
        int index = tabbedPane.getSelectedIndex();
        if (index == 0) {
            buttonPanel.configure(
                "Thema löschen", e -> onThemeDeleted(quizThemenPanel.getTitelText()),
                "Speichern", e -> onThemeSave(quizThemenPanel.getTitelText()),
                "Neue Frage", e -> onNewTheme(quizThemenPanel.getTitelText())
            );
        } else {
            buttonPanel.configure(
                "Antwort speichern", e -> antwortSpeichern(),
                "Antwort anzeigen", e -> loesungAnzeigen(),
                "Nächste Frage", e -> naechsteFrage()
            );
        }
    }
}
