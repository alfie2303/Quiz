package quizlogic;

import java.io.Serializable;

/**
 * Basisklasse für Quellobjekte mit einer ID.
 * Implementiert Serializable zum Speichern und Laden.
 */
public class QObject implements Serializable {
	 /** ID des Objekts, Standardwert -1 als Marker für noch nicht vergeben */
	private int id = -1;

	/**
     * Liefert die ID des Objekts.
     * @return ID als Integer
     */
	public int getId() {
		return id;
	}

	/**
     * Setzt die ID des Objekts.
     * @param id Neue ID
     */
	public void setId(int id) {
		this.id = id;
	}
}
