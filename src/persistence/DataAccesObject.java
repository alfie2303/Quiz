package persistence;

import java.io.Serializable;

/**
 * Basisklasse für persistente Datenobjekte mit einer ID.
 * Implementiert Serializable für Speicherung/Übertragung.
 */
public class DataAccesObject  implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	/** ID des Datenobjekts, initial -1 als Platzhalter für 
	 * noch nicht gespeicherte Objekte */
	private int id = -1;

	/**
     * Liefert die ID des Objekts.
     * @return ID als int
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
