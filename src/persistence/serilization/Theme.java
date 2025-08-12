package persistence.serilization;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

import persistence.DataAccesObject;

/**
 * Thema-Klasse für Quiz.
 * Speichert Titel und zugehörige Fragen.
 * Unterstützt persistente Speicherung/Lesen per Serialisierung.
 */
public class Theme extends DataAccesObject {

	/** Ordner für gespeicherte Themen-Dateien */
	private static final String FOLDER = "C:\\Users\\AlevKaracan\\Documents\\QuizData";	
	/** Dateipräfix für Topics */
	private static final String FILE = FOLDER + "\\Theme.";
	/** Titel des Themas */
	private String Title;
	/** Liste der Fragen dieses Themas */
	private ArrayList<Question> questions;
	
	/**
     * Speichert das Theme-Objekt (serialisiert in Datei).
     */
	public void save() {

		FileOutputStream fileOutputStream;
		try {
			if (getId() == -1)
				setId(createNewId());
				
			fileOutputStream = new FileOutputStream(FILE + getId());

			ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
			objectOutputStream.writeObject(this);
			objectOutputStream.flush();
			objectOutputStream.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
     * Liest ein Theme anhand seiner ID aus der Datei.
     * @param id ID des Themas
     * @return Geladenes Theme-Objekt oder null bei Fehler
     */
	public static Theme readById(int id) {
		Theme theme = null;
		try {
			FileInputStream fileInputStream = new FileInputStream(FILE + id);
			ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
			theme = (Theme) objectInputStream.readObject();
			objectInputStream.close();
			return theme;
		} catch (ClassNotFoundException | IOException e) {
			e.printStackTrace();
		}
		return theme;
	}

	/**
     * Gibt den Titel zurück.
     * @return Titel des Themas
     */
	public String getTitle() {
		return Title;
	}

	/**
     * Setzt den Titel des Themas.
     * @param title Neuer Titel
     */
	public void setTitle(String title) {
		Title = title;
	}

	/**
     * Gibt die Liste der Fragen dieses Themas zurück.
     * @return ArrayList mit Fragen
     */
	public ArrayList<Question> getQuestions() {
		return questions;
	}

	/**
     * Setzt die Liste der Fragen.
     * @param questions Neue Fragenliste
     */
	public void setQuestions(ArrayList<Question> questions) {
		this.questions = questions;
	}

	/**
     * Erzeugt eine neue ID anhand der Anzahl Dateien im Themen-Ordner.
     * @return Neue ID, die noch nicht existiert
     */
	public int createNewId() {

		File folder = new File(FOLDER);
		int count = 0;

		for (final File fileEntry : folder.listFiles()) {
			if (!fileEntry.isDirectory())
				count++;
		}
		return ++count;
	}

}
