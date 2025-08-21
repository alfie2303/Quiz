package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import persistence.serilization.Thema;

/**
* Panel zur Anzeige der Lösung / Quizsteuerung.
*/
public class LoesungViewPanel extends JPanel {

private QuizPlayDelegator quizDelegator;
private JComboBox<String> themaCombo;
private JButton btnQuizStart;
private JButton btnQuizBeenden; // Quiz beenden Button
private JTextArea infoArea;
private List<Thema> themen; // kommt vom MainPanel

public LoesungViewPanel() {
setPreferredSize(new Dimension(GuiConstants.PANEL_WIDTH, GuiConstants.PANEL_HEIGHT));
setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_SMALL));

JLabel lbl = new JLabel("Quiz-Thema auswählen:");
lbl.setAlignmentX(LEFT_ALIGNMENT);
add(lbl);

themaCombo = new JComboBox<>();
themaCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, GuiConstants.COMBOBOX_HEIGHT));
themaCombo.setAlignmentX(LEFT_ALIGNMENT);
add(themaCombo);

add(Box.createVerticalStrut(6));

// Quiz starten Button
btnQuizStart = new JButton("Quiz starten");
btnQuizStart.setAlignmentX(LEFT_ALIGNMENT);
btnQuizStart.addActionListener(e -> {
if (quizDelegator != null) quizDelegator.startQuiz();
});
add(btnQuizStart);

// Quiz beenden Button - an derselben Position wie Start-Button
btnQuizBeenden = new JButton("Quiz beenden");
btnQuizBeenden.setAlignmentX(LEFT_ALIGNMENT);
btnQuizBeenden.setVisible(false); // Initial nicht sichtbar
btnQuizBeenden.addActionListener(e -> {
if (quizDelegator != null) quizDelegator.finishQuiz();
});
add(btnQuizBeenden);

add(Box.createVerticalStrut(GuiConstants.VERTICAL_GAP_MEDIUM));

infoArea = new JTextArea();
infoArea.setEditable(false);
infoArea.setLineWrap(true);
infoArea.setWrapStyleWord(true);

JScrollPane sp = new JScrollPane(infoArea,
JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
sp.setPreferredSize(new Dimension(GuiConstants.TEXTAREA_WIDTH, GuiConstants.TEXTAREA_HEIGHT));
sp.setAlignmentX(LEFT_ALIGNMENT);

add(sp);
add(Box.createVerticalGlue());
}

/* ---------- öffentliche API ---------- */

public void setThemen(List<Thema> themen) {
this.themen = themen;
themaCombo.removeAllItems();
themaCombo.addItem("Alle Themen");
if (themen != null) {
for (Thema t : themen) themaCombo.addItem(t.getTitle());
}
themaCombo.setSelectedIndex(0);
}

public Thema getAusgewaehltesThema() {
int idx = themaCombo.getSelectedIndex();
if (idx <= 0) return null; // Index 0 == „Alle Themen"
return (themen != null && idx-1 < themen.size()) ? themen.get(idx-1) : null;
}

public boolean isAlleThemenGewählt() {
return themaCombo.getSelectedIndex() == 0;
}

public void setQuizDelegator(QuizPlayDelegator d) { 
this.quizDelegator = d; 
}

public void setInfoText(String txt) { 
infoArea.setText(txt != null ? txt : ""); 
}

/**
* Aktualisiert den Status der Quiz-Buttons.
* @param running true wenn Quiz läuft, false wenn beendet
*/
public void setQuizStatus(boolean running) {
btnQuizStart.setVisible(!running);
btnQuizBeenden.setVisible(running);
}
}

