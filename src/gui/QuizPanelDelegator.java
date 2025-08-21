package gui;

/**
 * Ermöglicht die Kommunikation vom Panel zum MainPanel (z.B. bei Auswahlen und Buttonaktionen).
 */
public interface QuizPanelDelegator {
	/** Wechselt zur nächsten Frage. */
	void naechsteFrage();
    
	/** Speichert aktuelle Antworten bzw. Eingaben. */
	void antwortSpeichern();
	
	void frageloeschen();

    /** Zeigt die Lösung der aktuellen Frage an. */
	void loesungAnzeigen();
    
	/** Reagiert auf Themen-Wechsel in ComboBox. */
	void themaauswahl();
    
	/** Reagiert auf Frage-Wechsel in Fragenliste. */
	void frageauswahl();
    
	/** Zum Panel-Wechsel oder Rücksprung, ggf. auch Navigation. */
	void zeigeFragenPanel();
}
