package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import persistence.mariaDB.QuizDatabaseManager;
import persistence.serilization.Answer;
import persistence.serilization.Question;
import persistence.serilization.Thema;

/**
* Hauptpanel des Editors + Quiz-Play-Modus.
*/
public class QuizMainPanel extends JPanel
implements QuizPanelDelegator, QuizThemeDelegator {

/* ---------------- Daten ---------------- */
private ArrayList<Thema> themen = new ArrayList<>();

/* ---------------- UI-Panels ------------- */
private QuestionPanel questionPanel;
private QuizThemenPanel quizThemenPanel;
private QListPanel qListPanelFragen;
private QListPanel qListPanelThemen;
private QuizThemenListe quizThemenListe;
private QuizPlayPanel quizPlayPanel;
private ButtonPanel buttonPanel;
private final JTabbedPane tabbedPane = new JTabbedPane();

/* ---------------- Quiz-State ------------ */
private List<Question> currentQuizQuestions;
private int currentQuizIndex = 0;
private boolean quizActive = false;

/* ===================================================================== */
/* Konstruktor */
/* ===================================================================== */
public QuizMainPanel() {
super();
initData();
initComponents();
initLayout();
selectStartQuestion();
tabbedPane.addChangeListener(e -> updateButtonPanel());
updateButtonPanel();
}

/* ===================================================================== */
/* Daten initial laden */
/* ===================================================================== */
private void initData() {
try {
QuizDatabaseManager db = new QuizDatabaseManager();
ArrayList<Thema> dbThemes = db.getAllThemes();
if (dbThemes != null) themen = dbThemes;
} catch (Exception ex) {
ex.printStackTrace();
}
}

/* ===================================================================== */
/* Komponenten erzeugen */
/* ===================================================================== */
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

/* ------- Quiz-Panel -------- */
quizPlayPanel = new QuizPlayPanel();
quizPlayPanel.setQuizMode(true); // Textfelder read-only, Checkboxen aktiv
quizPlayPanel.getLoesungViewPanel().setThemen(themen);
quizPlayPanel.getLoesungViewPanel().setQuizDelegator(new QuizPlayDelegator() {
@Override public void startQuiz() { startNewQuiz(); }
@Override public void submitAnswer() { submitCurrentAnswer(); }
@Override public void showSolution() { showCurrentSolution(); }
@Override public void finishQuiz() { finishCurrentQuiz(); }
@Override public void onThemeSelection() { onQuizThemeSelection(); }
@Override public void previousQuestion() { gotoPreviousQuestion(); }
});
}

/* ===================================================================== */
/* Layout aufbauen */
/* ===================================================================== */
private void initLayout() {
setLayout(new BorderLayout());

/* --- Tab: Themen ------------------------------------------------- */
JPanel tabThemen = new JPanel();
tabThemen.setLayout(new BoxLayout(tabThemen, BoxLayout.X_AXIS));
tabThemen.add(quizThemenPanel);
tabThemen.add(Box.createHorizontalStrut(18));
tabThemen.add(quizThemenListe);

/* --- Tab: Fragen ------------------------------------------------- */
JPanel tabFragen = new JPanel();
tabFragen.setLayout(new BoxLayout(tabFragen, BoxLayout.X_AXIS));
tabFragen.add(questionPanel);
tabFragen.add(Box.createHorizontalStrut(18));
tabFragen.add(qListPanelFragen);

/* --- Tabs hinzufügen -------------------------------------------- */
tabbedPane.addTab("Quizthemen", tabThemen);
tabbedPane.addTab("Quizfragen", tabFragen);
tabbedPane.addTab("Quiz", quizPlayPanel);

add(tabbedPane, BorderLayout.CENTER);
add(buttonPanel, BorderLayout.SOUTH);
}

/* ===================================================================== */
/* Startauswahl */
/* ===================================================================== */
private void selectStartQuestion() {
if (!themen.isEmpty() && !themen.get(0).getQuestions().isEmpty()) {
Question q = themen.get(0).getQuestions().get(0);
qListPanelFragen.setSelectedQuestion(q);
questionPanel.fillWithData(q);
}
}

public ArrayList<Thema> getThemen() { return themen; }

/* ********************************************************************* */
/* DELEGATOR-METHODEN FÜR LISTEN UND BUTTONS */
/* ********************************************************************* */
@Override public void themaauswahl() { handleThemaAuswahl(); }
@Override public void frageauswahl() { handleFrageAuswahl(); }
@Override public void loesungAnzeigen() { showCurrentSolution(); }
@Override public void zeigeFragenPanel() { /* k.A. */ }
@Override public void antwortSpeichern() { saveCurrentQuestion(); }
@Override public void frageloeschen() { deleteCurrentQuestion(); }
@Override public void naechsteFrage() { createEmptyQuestion(); }
@Override public void onThemeDeleted(String t) { deleteTheme(); }
@Override public void onThemeSave(String t) { saveTheme(); }
@Override public void onNewTheme(String t) { newTheme(); }

/* ===================================================================== */
/* Themen- bzw. Frage-Auswahl */
/* ===================================================================== */
private void handleThemaAuswahl() {
int tab = tabbedPane.getSelectedIndex();
QListPanel active = (tab==0) ? qListPanelThemen : qListPanelFragen;
int idx = active.getThemaComboBox().getSelectedIndex();
if (idx>=0 && idx<themen.size()) {
List<Question> fragen = themen.get(idx).getQuestions();
active.setFragen(fragen);
if (tab==1 && !fragen.isEmpty()) questionPanel.fillWithData(fragen.get(0));
} else if (tab==1) {
questionPanel.fillWithData(null);
}
}

private void handleFrageAuswahl() {
if (tabbedPane.getSelectedIndex()==1) {
Question sel = qListPanelFragen.getSelectedQuestion();
questionPanel.fillWithData(sel);
} else {
Thema t = quizThemenListe.getSelectedThema();
if (t!=null) {
quizThemenPanel.setTitelText(t.getTitle());
quizThemenPanel.setInfoText (t.getText());
}
}
}

/* ===================================================================== */
/* ---------- Quiz-FUNKTIONALITÄT ---------------------------------- */
/* ===================================================================== */

/* --------- Quiz starten --------------------------------------------- */

/* --------- Quiz starten --------------------------------------------- */
private void startNewQuiz() {
LoesungViewPanel lvp = quizPlayPanel.getLoesungViewPanel();
    
// 1. SCHRITT: Anzahl der Fragen abfragen
int anzahlFragen = frageAnzahlFragen();
if (anzahlFragen <= 0) {
return; // Abbruch durch Benutzer
}
    
// 2. SCHRITT: Themen-Auswahl
List<Thema> ausgewaehlteThemen = frageThemenAuswahl();
if (ausgewaehlteThemen == null) {
return; // Abbruch durch Benutzer
}
    
// 3. SCHRITT: Fragen-Pool erstellen
List<Question> fragenPool = new ArrayList<>();
    
if (ausgewaehlteThemen.isEmpty()) {
// "Alle Themen" ausgewählt
for (Thema t : themen) {
fragenPool.addAll(t.getQuestions());
}
} else {
// Spezifische Themen ausgewählt
for (Thema t : ausgewaehlteThemen) {
fragenPool.addAll(t.getQuestions());
}
}
    
// 4. SCHRITT: Prüfen ob genügend Fragen vorhanden
if (fragenPool.isEmpty()) {
JOptionPane.showMessageDialog(this,
"Für die Auswahl sind keine Fragen vorhanden.",
"Keine Fragen",
JOptionPane.WARNING_MESSAGE);
return;
}
    
if (fragenPool.size() < anzahlFragen) {
int confirm = JOptionPane.showConfirmDialog(this,
"Es sind nur " + fragenPool.size() + " Fragen verfügbar.\n" +
"Möchten Sie mit " + fragenPool.size() + " Fragen fortfahren?",
"Weniger Fragen verfügbar",
JOptionPane.YES_NO_OPTION,
JOptionPane.QUESTION_MESSAGE);
        
if (confirm != JOptionPane.YES_OPTION) {
return;
}
anzahlFragen = fragenPool.size();
}
    
// 5. SCHRITT: Zufällige Auswahl und Quiz starten
Collections.shuffle(fragenPool);
currentQuizQuestions = fragenPool.subList(0, anzahlFragen);
currentQuizIndex = 0;
quizActive = true;
    
lvp.setQuizStatus(true); // Zeigt jetzt auch den Beenden-Button
    
String themenText = ausgewaehlteThemen.isEmpty() ? 
"ALLE Themen" : 
ausgewaehlteThemen.stream().map(Thema::getTitle).collect(Collectors.joining(", "));
    
lvp.setInfoText("Quiz gestartet!\n" +
"Themen: " + themenText + "\n" +
"Anzahl Fragen: " + anzahlFragen);
    
showCurrentQuizQuestion();
updateButtonPanel();
}

//private void startNewQuiz() {
//LoesungViewPanel lvp = quizPlayPanel.getLoesungViewPanel();
//    
//// 1. SCHRITT: Anzahl der Fragen abfragen
//int anzahlFragen = frageAnzahlFragen();
//if (anzahlFragen <= 0) {
//return; // Abbruch durch Benutzer
//}
//    
//// 2. SCHRITT: Themen-Auswahl
//List<Thema> ausgewaehlteThemen = frageThemenAuswahl();
//if (ausgewaehlteThemen == null) {
//return; // Abbruch durch Benutzer
//}
//    
//// 3. SCHRITT: Fragen-Pool erstellen
//List<Question> fragenPool = new ArrayList<>();
//    
//if (ausgewaehlteThemen.isEmpty()) {
//// "Alle Themen" ausgewählt
//for (Thema t : themen) {
//fragenPool.addAll(t.getQuestions());
//}
//} else {
//// Spezifische Themen ausgewählt
//for (Thema t : ausgewaehlteThemen) {
//fragenPool.addAll(t.getQuestions());
//}
//}
//    
//// 4. SCHRITT: Prüfen ob genügend Fragen vorhanden
//if (fragenPool.isEmpty()) {
//JOptionPane.showMessageDialog(this,
//"Für die Auswahl sind keine Fragen vorhanden.",
//"Keine Fragen",
//JOptionPane.WARNING_MESSAGE);
//return;
//}
//    
//if (fragenPool.size() < anzahlFragen) {
//int confirm = JOptionPane.showConfirmDialog(this,
//"Es sind nur " + fragenPool.size() + " Fragen verfügbar.\n" +
//"Möchten Sie mit " + fragenPool.size() + " Fragen fortfahren?",
//"Weniger Fragen verfügbar",
//JOptionPane.YES_NO_OPTION,
//JOptionPane.QUESTION_MESSAGE);
//        
//if (confirm != JOptionPane.YES_OPTION) {
//return;
//}
//anzahlFragen = fragenPool.size();
//}
//    
//// 5. SCHRITT: Zufällige Auswahl und Quiz starten
//Collections.shuffle(fragenPool);
//currentQuizQuestions = fragenPool.subList(0, anzahlFragen);
//currentQuizIndex = 0;
//quizActive = true;
//    
//lvp.setQuizStatus(true);
//    
//String themenText = ausgewaehlteThemen.isEmpty() ? 
//"ALLE Themen" : 
//ausgewaehlteThemen.stream().map(Thema::getTitle).collect(Collectors.joining(", "));
//    
//lvp.setInfoText("Quiz gestartet!\n" +
//"Themen: " + themenText + "\n" +
//"Anzahl Fragen: " + anzahlFragen);
//    
//showCurrentQuizQuestion();
//updateButtonPanel();
//}

/**
 * Fragt den Benutzer nach der gewünschten Anzahl Quiz-Fragen.
 * @return Anzahl der Fragen, oder 0 bei Abbruch
 */
private int frageAnzahlFragen() {
String[] optionen = {"5", "10", "15", "20", "25", "Eigene Anzahl..."};
    
String auswahl = (String) JOptionPane.showInputDialog(this,
"Wie viele Fragen soll das Quiz haben?",
"Quiz-Anzahl wählen",
JOptionPane.QUESTION_MESSAGE,
null,
optionen,
optionen[1]); // Standard: 10 Fragen
    
if (auswahl == null) {
return 0; // Abbruch
}
    
if (auswahl.equals("Eigene Anzahl...")) {
String eingabe = JOptionPane.showInputDialog(this,
"Bitte geben Sie die gewünschte Anzahl Fragen ein:",
"Eigene Anzahl",
JOptionPane.QUESTION_MESSAGE);
        
if (eingabe == null) {
return 0; // Abbruch
}
        
try {
int anzahl = Integer.parseInt(eingabe.trim());
if (anzahl <= 0) {
JOptionPane.showMessageDialog(this,
"Bitte geben Sie eine positive Zahl ein!",
"Ungültige Eingabe",
JOptionPane.ERROR_MESSAGE);
return frageAnzahlFragen(); // Erneut fragen
}
return anzahl;
} catch (NumberFormatException e) {
JOptionPane.showMessageDialog(this,
"Bitte geben Sie eine gültige Zahl ein!",
"Ungültige Eingabe",
JOptionPane.ERROR_MESSAGE);
return frageAnzahlFragen(); // Erneut fragen
}
} else {
return Integer.parseInt(auswahl);
}
}

/**
 * Fragt den Benutzer nach den gewünschten Themen für das Quiz.
 * @return Liste der ausgewählten Themen, oder null bei Abbruch, leere Liste für "Alle Themen"
 */
private List<Thema> frageThemenAuswahl() {
// Panel für Checkbox-Auswahl erstellen
JPanel panel = new JPanel();
panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    
// "Alle Themen" Checkbox
JCheckBox alleThemenBox = new JCheckBox("Alle Themen (gemischt)", true);
alleThemenBox.setFont(alleThemenBox.getFont().deriveFont(Font.BOLD));
panel.add(alleThemenBox);
panel.add(Box.createVerticalStrut(10));
    
// Separator
panel.add(new JSeparator());
panel.add(Box.createVerticalStrut(10));
    
// Einzelne Themen-Checkboxen
List<JCheckBox> themenBoxen = new ArrayList<>();
for (Thema thema : themen) {
JCheckBox box = new JCheckBox(thema.getTitle() + " (" + thema.getQuestions().size() + " Fragen)");
box.setEnabled(false); // Initial deaktiviert, da "Alle Themen" ausgewählt ist
themenBoxen.add(box);
panel.add(box);
}
    
// ActionListener für "Alle Themen" Checkbox
alleThemenBox.addActionListener(e -> {
boolean alleSelected = alleThemenBox.isSelected();
for (JCheckBox box : themenBoxen) {
box.setEnabled(!alleSelected);
if (alleSelected) {
box.setSelected(false);
}
}
});
    
// ActionListener für einzelne Themen-Checkboxen
for (JCheckBox box : themenBoxen) {
box.addActionListener(e -> {
// Wenn ein einzelnes Thema ausgewählt wird, "Alle Themen" deaktivieren
boolean anySelected = themenBoxen.stream().anyMatch(JCheckBox::isSelected);
if (anySelected) {
alleThemenBox.setSelected(false);
}
});
}
    
int result = JOptionPane.showConfirmDialog(this,
panel,
"Quiz-Themen auswählen",
JOptionPane.OK_CANCEL_OPTION,
JOptionPane.QUESTION_MESSAGE);
    
if (result != JOptionPane.OK_OPTION) {
return null; // Abbruch
}
    
List<Thema> ausgewaehlteThemen = new ArrayList<>();
    
if (alleThemenBox.isSelected()) {
// Alle Themen → leere Liste zurückgeben als Signal
return ausgewaehlteThemen;
}
    
// Einzelne ausgewählte Themen sammeln
for (int i = 0; i < themenBoxen.size(); i++) {
if (themenBoxen.get(i).isSelected()) {
ausgewaehlteThemen.add(themen.get(i));
}
}
    
if (ausgewaehlteThemen.isEmpty()) {
JOptionPane.showMessageDialog(this,
"Bitte wählen Sie mindestens ein Thema aus!",
"Keine Auswahl",
JOptionPane.WARNING_MESSAGE);
return frageThemenAuswahl(); // Erneut fragen
}
    
return ausgewaehlteThemen;
}

/* --------- Frage anzeigen ------------------------------------------- */
private void showCurrentQuizQuestion() {
if (currentQuizQuestions==null || currentQuizIndex>=currentQuizQuestions.size()) return;
Question q = currentQuizQuestions.get(currentQuizIndex);
quizPlayPanel.getQuestionPanel().fillWithDataForQuiz(q);
quizPlayPanel.getQuestionPanel().clearHighlight();
quizPlayPanel.getQuestionPanel().setStatusMessage(
"Frage "+(currentQuizIndex+1)+" von "+currentQuizQuestions.size());

// *** NEU: Lösungstext beim Wechsel zur nächsten Quiz-Frage löschen ***
quizPlayPanel.getLoesungViewPanel().setInfoText("");
}

/* --------- Antwort speichern ---------------------------------------- */
private void submitCurrentAnswer() {
if (!quizActive) return;
Question q = currentQuizQuestions.get(currentQuizIndex);
JCheckBox[] boxen = quizPlayPanel.getQuestionPanel().getRichtigBoxen();

// Alle Benutzer-Auswahlen sammeln
List<Integer> userSelections = new ArrayList<>();
for (int i=0;i<boxen.length;i++) {
if (boxen[i].isSelected()) userSelections.add(i);
}

// Richtige Antworten ermitteln
List<Answer> ans = q.getAnswers();
List<Integer> correctAnswers = new ArrayList<>();
for (int i=0;i<ans.size();i++) {
if (ans.get(i).isCorrect()) correctAnswers.add(i);
}

// Antworten hervorheben
highlightAnswers(correctAnswers, userSelections);
showSolutionInfo(q, correctAnswers, userSelections);
}

/* --------- Lösung anzeigen ohne Benutzer-Antwort ------------------- */
private void showCurrentSolution() {
if (!quizActive) return;
Question q = currentQuizQuestions.get(currentQuizIndex);

// Benutzer-Auswahlen sammeln
List<Integer> userSelections = new ArrayList<>();
JCheckBox[] boxen = quizPlayPanel.getQuestionPanel().getRichtigBoxen();
for (int i=0;i<boxen.length;i++) {
if (boxen[i].isSelected()) userSelections.add(i);
}

// Richtige Antworten ermitteln
List<Answer> ans = q.getAnswers();
List<Integer> correctAnswers = new ArrayList<>();
for (int i=0;i<ans.size();i++) {
if (ans.get(i).isCorrect()) correctAnswers.add(i);
}

// Antworten hervorheben und Lösung anzeigen
highlightAnswers(correctAnswers, userSelections);
showSolutionInfo(q, correctAnswers, userSelections);
}

/* --------- Antworten visuell hervorheben ---------------------------- */
private void highlightAnswers(List<Integer> correctAnswers, List<Integer> userSelections) {
JCheckBox[] richtigBoxen = quizPlayPanel.getQuestionPanel().getRichtigBoxen();
JTextField[] antwortFelder = quizPlayPanel.getQuestionPanel().getAntwortFelder();
Color readonlyColor = new Color(245, 245, 245);

for (int i = 0; i < richtigBoxen.length; i++) {
if (correctAnswers.contains(i)) {
// Richtige Antwort grün hervorheben
antwortFelder[i].setBackground(Color.GREEN);
richtigBoxen[i].setBackground(Color.GREEN);
} else if (userSelections.contains(i)) {
// Falsche Benutzer-Auswahl rot hervorheben
antwortFelder[i].setBackground(Color.RED);
richtigBoxen[i].setBackground(Color.RED);
} else {
// Andere Antworten normal
antwortFelder[i].setBackground(readonlyColor);
richtigBoxen[i].setBackground(null);
}
}
quizPlayPanel.getQuestionPanel().repaint();
}

/* --------- Lösung im TextArea anzeigen ------------------------------ */
private void showSolutionInfo(Question q, List<Integer> correctAnswers, List<Integer> userSelections) {
LoesungViewPanel lvp = quizPlayPanel.getLoesungViewPanel();
List<Answer> answers = q.getAnswers();
StringBuilder loesungsText = new StringBuilder();

loesungsText.append("=== LÖSUNG ===\n\n");
loesungsText.append("Frage: ").append(q.getTitle()).append("\n\n");

// Alle richtigen Antworten auflisten
loesungsText.append("Richtige Antwort(en):\n");
for (int correctIdx : correctAnswers) {
if (correctIdx < answers.size()) {
loesungsText.append("✓ ").append(answers.get(correctIdx).getText()).append("\n");
}
}

loesungsText.append("\n");

// Benutzer-Auswertung
if (userSelections.isEmpty()) {
loesungsText.append("Sie haben keine Antwort ausgewählt.");
} else {
boolean isCompletelyCorrect = userSelections.size() == correctAnswers.size() &&
userSelections.containsAll(correctAnswers);

if (isCompletelyCorrect) {
loesungsText.append("✓ Ihre Antwort war VOLLSTÄNDIG RICHTIG!\n");
} else {
loesungsText.append("✗ Ihre Antwort war FALSCH oder UNVOLLSTÄNDIG!\n");
}

loesungsText.append("\nIhre Auswahl:\n");
for (int userIdx : userSelections) {
if (userIdx < answers.size()) {
String symbol = correctAnswers.contains(userIdx) ? "✓" : "✗";
loesungsText.append(symbol).append(" ").append(answers.get(userIdx).getText()).append("\n");
}
}
}

lvp.setInfoText(loesungsText.toString());
}

/* --------- Weitere Quiz-Navigation --------------------------------- */
private void goToNextQuizQuestion() {
if (!quizActive || currentQuizQuestions==null) return;
if (currentQuizIndex < currentQuizQuestions.size()-1) {
currentQuizIndex++;
showCurrentQuizQuestion();
} else {
finishCurrentQuiz();
}
}


private void finishCurrentQuiz() {
quizActive = false;
LoesungViewPanel lvp = quizPlayPanel.getLoesungViewPanel();
lvp.setQuizStatus(false); // Versteckt jetzt den Beenden-Button und zeigt Start-Button
lvp.setInfoText("Quiz beendet! Sie können ein neues Quiz starten.");
updateButtonPanel();
}

//private void finishCurrentQuiz() {
//quizActive = false;
//LoesungViewPanel lvp = quizPlayPanel.getLoesungViewPanel();
//lvp.setQuizStatus(false);
//lvp.setInfoText("Quiz beendet! Sie können ein neues Quiz starten.");
//updateButtonPanel();
//}

private void onQuizThemeSelection() { /* Optional implementieren */ }

private void gotoPreviousQuestion() {
if (currentQuizIndex>0) { currentQuizIndex--; showCurrentQuizQuestion(); }
}

/* ===================================================================== */
/* ---------- CRUD -Fragen & Themen ---------------------------------- */
/* ===================================================================== */

/**
 * Erstellt eine neue leere Frage und übernimmt das ausgewählte Thema.
 * Setzt den Fokus auf das Titel-Feld.
 */
private void createEmptyQuestion() {
// Aktuell ausgewähltes Thema ermitteln
String selectedTheme = null;
int selectedThemeIndex = qListPanelFragen.getThemaComboBox().getSelectedIndex();
if (selectedThemeIndex >= 0 && selectedThemeIndex < themen.size()) {
selectedTheme = themen.get(selectedThemeIndex).getTitle();
}

// Formular links leeren
questionPanel.fillWithData(null);

// Ausgewähltes Thema wieder setzen
if (selectedTheme != null) {
questionPanel.getThemaFeld().setText(selectedTheme);
}

// Auswahl in der Fragenliste aufheben
qListPanelFragen.clearSelection();

// Fokus auf das TITEL-Textfeld setzen (nicht Thema!)
SwingUtilities.invokeLater(() -> {
questionPanel.getTitelFeld().requestFocus();
});

// Status-Meldung setzen
questionPanel.setStatusMessage("Neue Frage wird erstellt...");
}

/**
 * Speichert die aktuelle Frage in die Datenbank mit vollständiger Validierung.
 */
private void saveCurrentQuestion() {
// 1. Thema-Validierung
String thema = questionPanel.getThemaFeld().getText();
if (thema == null || thema.trim().isEmpty()) {
questionPanel.setStatusMessage("Fehler: Bitte geben Sie ein Thema ein!");
SwingUtilities.invokeLater(() -> {
questionPanel.getThemaFeld().requestFocus();
});
return;
}

// 2. Titel-Validierung
String titel = questionPanel.getTitelFeld().getText();
if (titel == null || titel.trim().isEmpty()) {
questionPanel.setStatusMessage("Fehler: Bitte geben Sie einen Titel ein!");
SwingUtilities.invokeLater(() -> {
questionPanel.getTitelFeld().requestFocus();
});
return;
}

// 3. Frage-Validierung
String frageText = questionPanel.getFrageFeld().getText();
if (frageText == null || frageText.trim().isEmpty()) {
questionPanel.setStatusMessage("Fehler: Bitte geben Sie eine Frage ein!");
SwingUtilities.invokeLater(() -> {
questionPanel.getFrageFeld().requestFocus();
});
return;
}

// 4. Antworten-Validierung
JTextField[] antwortFelder = questionPanel.getAntwortFelder();
JCheckBox[] richtigBoxen = questionPanel.getRichtigBoxen();
List<Answer> answers = new ArrayList<>();
boolean hatAntworten = false;
boolean hatRichtigeAntwort = false;

for (int i = 0; i < antwortFelder.length; i++) {
String antwortText = antwortFelder[i].getText();
if (antwortText != null && !antwortText.trim().isEmpty()) {
hatAntworten = true;
boolean isCorrect = richtigBoxen[i].isSelected();
if (isCorrect) hatRichtigeAntwort = true;
answers.add(new Answer(antwortText.trim(), isCorrect));
}
}

// Mindestens eine Antwort erforderlich
if (!hatAntworten) {
questionPanel.setStatusMessage("Fehler: Bitte geben Sie mindestens eine Antwort ein!");
SwingUtilities.invokeLater(() -> {
antwortFelder[0].requestFocus();
});
return;
}

// Mindestens eine richtige Antwort erforderlich
if (!hatRichtigeAntwort) {
questionPanel.setStatusMessage("Fehler: Bitte markieren Sie mindestens eine richtige Antwort!");
return;
}

try {
QuizDatabaseManager db = new QuizDatabaseManager();

// Frage-Objekt erstellen oder aktualisieren
Question selectedQuestion = qListPanelFragen.getSelectedQuestion();
Question questionToSave;

if (selectedQuestion != null) {
// Update einer existierenden Frage
questionToSave = selectedQuestion;
questionToSave.setTitle(titel.trim());
questionToSave.setText(frageText.trim());
questionToSave.setThemeTitle(thema.trim());
questionToSave.setAnswers(answers);
} else {
// Neue Frage erstellen
questionToSave = new Question();
questionToSave.setTitle(titel.trim());
questionToSave.setText(frageText.trim());
questionToSave.setThemeTitle(thema.trim());
questionToSave.setAnswers(answers);
}

// In Datenbank speichern
String result = db.saveQuestion(questionToSave);
if (result != null) {
// Fehler beim Speichern
questionPanel.setStatusMessage("Fehler beim Speichern: " + result);
} else {
// Erfolgreich gespeichert
questionPanel.setStatusMessage("Frage erfolgreich gespeichert: " + questionToSave.getTitle());

// Themenlisten aktualisieren
reloadThemenFromDatabase();
refreshThemenListen();

// Gespeicherte Frage in der Liste auswählen
// (Da die Frage zu einem Thema gehört, müssen wir das entsprechende Thema erst auswählen)
selectThemeAndQuestion(questionToSave);
}
} catch (Exception ex) {
questionPanel.setStatusMessage("Fehler beim Speichern: " + ex.getMessage());
ex.printStackTrace();
}
}

/**
 * Löscht die ausgewählte Frage aus der Datenbank.
 */
private void deleteCurrentQuestion() {
// Prüfen ob eine Frage ausgewählt ist
Question selectedQuestion = qListPanelFragen.getSelectedQuestion();
if (selectedQuestion == null) {
questionPanel.setStatusMessage("Fehler: Bitte wählen Sie eine Frage zum Löschen aus!");
return;
}

// Bestätigung vom Benutzer einholen
int confirm = JOptionPane.showConfirmDialog(
this,
"Möchten Sie die Frage '" + selectedQuestion.getTitle() + "' wirklich löschen?",
"Frage löschen",
JOptionPane.YES_NO_OPTION,
JOptionPane.WARNING_MESSAGE
);

if (confirm != JOptionPane.YES_OPTION) {
questionPanel.setStatusMessage("Löschvorgang abgebrochen.");
return;
}

try {
QuizDatabaseManager db = new QuizDatabaseManager();
String result = db.deleteQuestion(selectedQuestion);

if (result != null) {
// Fehler beim Löschen
questionPanel.setStatusMessage("Fehler beim Löschen: " + result);
} else {
// Erfolgreich gelöscht
questionPanel.setStatusMessage("Frage erfolgreich gelöscht: " + selectedQuestion.getTitle());

// Formular leeren
questionPanel.fillWithData(null);

// Themenlisten aktualisieren
reloadThemenFromDatabase();
refreshThemenListen();

// Auswahl aufheben
qListPanelFragen.clearSelection();
}
} catch (Exception ex) {
questionPanel.setStatusMessage("Fehler beim Löschen: " + ex.getMessage());
ex.printStackTrace();
}
}

/**
 * Erstellt ein neues leeres Thema und setzt den Fokus auf das Titel-Feld.
 */
private void newTheme() {
// Formular links leeren
quizThemenPanel.setTitelText("");
quizThemenPanel.setInfoText("");

// Auswahl in der Themenliste rechts aufheben
quizThemenListe.clearSelection();

// Fokus auf das Titel-Textfeld setzen
SwingUtilities.invokeLater(() -> {
quizThemenPanel.getTitelFeld().requestFocus();
});

// Status-Meldung setzen
quizThemenPanel.setMeldung("Neues Thema wird erstellt...");
}

/**
 * Speichert das aktuelle Thema in die Datenbank.
 */
private void saveTheme() {
// Titel-Validierung
String titel = quizThemenPanel.getTitelText();
if (titel == null || titel.trim().isEmpty()) {
quizThemenPanel.setMeldung("Fehler: Bitte geben Sie einen Titel ein!");
SwingUtilities.invokeLater(() -> {
quizThemenPanel.getTitelFeld().requestFocus();
});
return;
}

try {
QuizDatabaseManager db = new QuizDatabaseManager();

// Prüfen ob es ein Update eines existierenden Themas ist
Thema selectedThema = quizThemenListe.getSelectedThema();
Thema themaToSave;

if (selectedThema != null) {
// Update eines existierenden Themas
themaToSave = selectedThema;
themaToSave.setTitle(titel.trim());
themaToSave.setText(quizThemenPanel.getInfoText());
} else {
// Neues Thema erstellen
themaToSave = new Thema(titel.trim());
themaToSave.setText(quizThemenPanel.getInfoText());
}

// In Datenbank speichern
String result = db.saveTheme(themaToSave);
if (result != null) {
// Fehler beim Speichern
quizThemenPanel.setMeldung("Fehler beim Speichern: " + result);
} else {
// Erfolgreich gespeichert
quizThemenPanel.setMeldung("Thema erfolgreich gespeichert: " + themaToSave.getTitle());

// Themenlisten aktualisieren
reloadThemenFromDatabase();
refreshThemenListen();

// Gespeichertes Thema in der Liste auswählen
quizThemenListe.setSelectedThemaByTitle(themaToSave.getTitle());
}
} catch (Exception ex) {
quizThemenPanel.setMeldung("Fehler beim Speichern: " + ex.getMessage());
ex.printStackTrace();
}
}

/**
 * Löscht das ausgewählte Thema aus der Datenbank.
 */
private void deleteTheme() {
// Prüfen ob ein Thema ausgewählt ist
Thema selectedThema = quizThemenListe.getSelectedThema();
if (selectedThema == null) {
quizThemenPanel.setMeldung("Fehler: Bitte wählen Sie ein Thema zum Löschen aus!");
return;
}

// Bestätigung vom Benutzer einholen
int confirm = JOptionPane.showConfirmDialog(
this,
"Möchten Sie das Thema '" + selectedThema.getTitle() + "' wirklich löschen?",
"Thema löschen",
JOptionPane.YES_NO_OPTION,
JOptionPane.WARNING_MESSAGE
);

if (confirm != JOptionPane.YES_OPTION) {
quizThemenPanel.setMeldung("Löschvorgang abgebrochen.");
return;
}

try {
QuizDatabaseManager db = new QuizDatabaseManager();
String result = db.deleteTheme(selectedThema);

if (result != null) {
// Fehler beim Löschen
quizThemenPanel.setMeldung("Fehler beim Löschen: " + result);
} else {
// Erfolgreich gelöscht
quizThemenPanel.setMeldung("Thema erfolgreich gelöscht: " + selectedThema.getTitle());

// Formular leeren
quizThemenPanel.setTitelText("");
quizThemenPanel.setInfoText("");

// Themenlisten aktualisieren
reloadThemenFromDatabase();
refreshThemenListen();

// Auswahl aufheben
quizThemenListe.clearSelection();
}
} catch (Exception ex) {
quizThemenPanel.setMeldung("Fehler beim Löschen: " + ex.getMessage());
ex.printStackTrace();
}
}

/* ===================================================================== */
/* ---------- Hilfs-Methoden (refresh, reload, etc.) ---------------- */
/* ===================================================================== */

/**
 * Lädt alle Themen neu aus der Datenbank.
 */
private void reloadThemenFromDatabase() {
try {
QuizDatabaseManager db = new QuizDatabaseManager();
ArrayList<Thema> dbThemes = db.getAllThemes();
if (dbThemes != null) {
themen = dbThemes;
System.out.println("Themen neu geladen: " + themen.size() + " Themen");
}
} catch (Exception ex) {
System.err.println("Fehler beim Neu-Laden der Themen: " + ex.getMessage());
ex.printStackTrace();
}
}

/**
 * Aktualisiert alle Themenlisten-UI-Komponenten.
 */
private void refreshThemenListen() {
qListPanelFragen.setThemen(themen);
qListPanelThemen.setThemen(themen);
quizThemenListe.setThemen(themen);
quizPlayPanel.getLoesungViewPanel().setThemen(themen);
System.out.println("UI-Listen aktualisiert mit " + themen.size() + " Themen");
}

/**
 * Wählt das entsprechende Thema und die Frage in den Listen aus.
 */
private void selectThemeAndQuestion(Question question) {
if (question == null || question.getThemeTitle() == null) return;

// Thema in ComboBox auswählen
for (int i = 0; i < themen.size(); i++) {
if (themen.get(i).getTitle().equals(question.getThemeTitle())) {
qListPanelFragen.getThemaComboBox().setSelectedIndex(i);
qListPanelFragen.setFragen(themen.get(i).getQuestions());

// Frage in der Liste auswählen
qListPanelFragen.setSelectedQuestion(question);
break;
}
}
}

/* ===================================================================== */
/* Buttons je Tab konfigurieren */
/* ===================================================================== */
private void updateButtonPanel() {
int idx = tabbedPane.getSelectedIndex();

if (idx==0) { // Themen-Tab
buttonPanel.configure(
"Thema löschen", e->deleteTheme(),
"Thema speichern",e->saveTheme(),
"Neues Thema", e->newTheme()
);

// Buttons in Themen-Tab immer aktivieren
buttonPanel.getBtn1().setEnabled(true);
buttonPanel.getBtn2().setEnabled(true);
buttonPanel.getBtn3().setEnabled(true);

} else if (idx==1) { // Fragen-Tab
buttonPanel.configure(
"Frage löschen", e->deleteCurrentQuestion(),
"Frage speichern",e->saveCurrentQuestion(),
"Neue Frage", e->createEmptyQuestion()
);

// Buttons in Fragen-Tab immer aktivieren
buttonPanel.getBtn1().setEnabled(true);
buttonPanel.getBtn2().setEnabled(true);
buttonPanel.getBtn3().setEnabled(true);

} else { // Quiz-Tab
buttonPanel.configure(
"Lösung Zeigen", e->showCurrentSolution(),
"Antwort speichern",e->submitCurrentAnswer(),
"Nächste Frage", e->goToNextQuizQuestion()
);

// Buttons im Quiz-Tab nur aktivieren wenn Quiz läuft
buttonPanel.getBtn1().setEnabled(quizActive);
buttonPanel.getBtn2().setEnabled(quizActive);
buttonPanel.getBtn3().setEnabled(quizActive);
}
}
}

