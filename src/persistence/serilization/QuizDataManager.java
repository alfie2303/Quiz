package persistence.serilization;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import persistence.QuizDataInterface;

/**
 * QuizDataManager für Serialization-Ebene.
 * Nur Persistence-Klassen, keine quizlogic-Abhängigkeiten!
 */
public class QuizDataManager implements QuizDataInterface {

	private static final String FOLDER = ".\\quizData";
	private static final String FILE = FOLDER + "\\Theme.";

	@Override
	public Question getRandomQuestion(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ArrayList<Thema> getAllThemes() {
		ensureFolderExists();
		FileInputStream fileInputStream;
		Thema theme;
		ArrayList<Thema> list = new ArrayList<>();

		try {
			File folder = new File(FOLDER);
			System.out.println("Lade echte Themen aus Ordner: " + folder.getAbsolutePath());

			if(folder.listFiles() == null){
				System.out.println("Keine Dateien im Ordner gefunden - leere Liste zurückgeben");
				return new ArrayList<>();
			}

			File[] files = folder.listFiles();
			System.out.println("Anzahl gefundene Dateien: " + files.length);

			for (File fileEntry : files) {
				if (!fileEntry.isDirectory()) {
					System.out.println("Lade Datei: " + fileEntry.getName());
					try {
						fileInputStream = new FileInputStream(fileEntry);
						ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
						theme = (Thema) objectInputStream.readObject();
						list.add(theme);
						objectInputStream.close();
						System.out.println("Echtes Thema geladen: " + theme.getTitle() + " mit " + theme.getQuestions().size() + " Fragen");
					} catch (Exception fileException) {
						System.err.println("Fehler beim Laden der Datei " + fileEntry.getName() + ": " + fileException.getMessage());
						fileException.printStackTrace();
					}
				}
			}
		} catch (Exception e) {
			System.err.println("Fehler beim Laden der Themen: " + e.getMessage());
			e.printStackTrace();
		}

		System.out.println("Gesamt geladene echte Themen: " + list.size());
		return list;
	}

	@Override
	public ArrayList<Question> getQuestionsFor(Thema th) {
		if (th != null && th.getQuestions() != null) {
			return th.getQuestions();
		}
		return new ArrayList<>();
	}

	@Override
	public ArrayList<Answer> getAnswerFor(Question q) {
		if (q != null && q.getAnswers() != null) {
			return q.getAnswers();
		}
		return new ArrayList<>();
	}

	/**
	 * Erstellt den Speicher-Ordner falls er nicht existiert
	 */
	private void ensureFolderExists() {
		File folder = new File(FOLDER);
		if (!folder.exists()) {
			boolean created = folder.mkdirs();
			System.out.println("Ordner erstellt: " + created + " - " + folder.getAbsolutePath());
		}
	}

	@Override
	public String saveTheme(Thema th) {
		ensureFolderExists();
		FileOutputStream fileOutputStream;

		try {
			if (th.getId() == -1) {
				th.setId(createNewThemeId());
			}

			String fileName = FILE + th.getId();
			System.out.println("Speichere echtes Thema in Datei: " + fileName);

			fileOutputStream = new FileOutputStream(fileName);
			ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
			objectOutputStream.writeObject(th);
			objectOutputStream.flush();
			objectOutputStream.close();

			System.out.println("Echtes Thema erfolgreich gespeichert: " + th.getTitle() + " mit " + th.getQuestions().size() + " Fragen");
			return null; // null bedeutet Erfolg

		} catch (IOException e) {
			System.err.println("Fehler beim Speichern des Themas: " + e.getMessage());
			return e.getMessage();
		}
	}

	@Override
	public String deleteTheme(Thema th) {
		File file = new File(FILE + th.getId());
		boolean deleted = file.delete();
		System.out.println("Thema-Datei gelöscht: " + deleted);
		return null;
	}

	@Override
	public String saveQuestion(Question q) {
		if (q.getThemeTitle() == null || q.getThemeTitle().isEmpty()) {
			return "Fehler: Frage muss einem Thema zugeordnet sein.";
		}

		try {
			System.out.println("Speichere echte Frage: " + q.getTitle() + " zu Thema: " + q.getThemeTitle());

			// Thema finden oder erstellen
			Thema thema = findOrCreateTheme(q.getThemeTitle());

			// Frage zum Thema hinzufügen falls noch nicht vorhanden
			if (!thema.getQuestions().contains(q)) {
				thema.addQuestion(q);
			}

			// Thema speichern
			return saveTheme(thema);

		} catch (Exception e) {
			return "Fehler beim Speichern: " + e.getMessage();
		}
	}

	/**
	 * Löscht eine Frage aus dem zugehörigen Thema und speichert das Thema neu.
	 * @param q Zu löschende Frage
	 * @return null bei Erfolg, Fehlermeldung bei Problemen
	 */
	@Override
	public String deleteQuestion(Question q) {
		if (q == null || q.getThemeTitle() == null) {
			return "Fehler: Ungültige Frage oder kein Thema zugeordnet.";
		}
		
		try {
			System.out.println("Lösche Frage: " + q.getTitle() + " aus Thema: " + q.getThemeTitle());
			
			// Alle Themen laden
			ArrayList<Thema> alleThemen = getAllThemes();
			
			// Thema finden
			Thema zielThema = null;
			for (Thema thema : alleThemen) {
				if (thema.getTitle().equals(q.getThemeTitle())) {
					zielThema = thema;
					break;
				}
			}
			
			if (zielThema == null) {
				return "Fehler: Thema '" + q.getThemeTitle() + "' nicht gefunden.";
			}
			
			// Frage aus dem Thema entfernen
			boolean removed = zielThema.getQuestions().removeIf(question -> 
				question.getTitle().equals(q.getTitle()) && 
				question.getText().equals(q.getText())
			);
			
			if (!removed) {
				return "Fehler: Frage nicht im Thema gefunden.";
			}
			
			// Thema wieder speichern
			String saveResult = saveTheme(zielThema);
			if (saveResult != null) {
				return "Fehler beim Speichern nach Löschung: " + saveResult;
			}
			
			System.out.println("Frage erfolgreich gelöscht: " + q.getTitle());
			return null; // null bedeutet Erfolg
			
		} catch (Exception e) {
			System.err.println("Fehler beim Löschen der Frage: " + e.getMessage());
			return "Fehler beim Löschen: " + e.getMessage();
		}
	}

	/**
	 * Findet ein existierendes Thema oder erstellt ein neues
	 */
	private Thema findOrCreateTheme(String themaTitle) {
		ArrayList<Thema> alleThemen = getAllThemes();

		// In existierenden Themen suchen
		for (Thema t : alleThemen) {
			if (t.getTitle().equals(themaTitle)) {
				return t;
			}
		}

		// Neues Thema erstellen
		Thema neuesThema = new Thema(themaTitle);
		return neuesThema;
	}

	public int getThemesCount() {
		File folder = new File(FOLDER);
		int count = 0;
		if (folder.exists() && folder.listFiles() != null ) {
			for (final File fileEntry : folder.listFiles()) {
				if (!fileEntry.isDirectory())
					count++;
			}
		}
		return count;
	}

	/**
	 * id = Anzahl der Dateien im Folder + 1
	 *
	 * @return
	 */
	public int createNewThemeId() {
		return getThemesCount() + 1;
	}
}

