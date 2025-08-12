package gui;

import javax.swing.JFrame;

/**
 * Haupt-Frame für den Quiz Frage Editor.
 */
public class QFrame extends JFrame {

    /**
     * Erzeugt das Hauptfenster und initialisiert die Hauptansicht.
     */
    public QFrame() {
        setTitle("Quiz Frage Editor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        add(new QuizMainPanel());
        setVisible(true);
    }

    /**
     * Einstiegspunkt des Programms.
     * @param args Die Befehlszeilenargumente.
     */
    public static void main(String[] args) {
        new QFrame();
    }
}

