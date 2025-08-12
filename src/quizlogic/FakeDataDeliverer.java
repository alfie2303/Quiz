package quizlogic;

import java.util.ArrayList;
import java.util.Random;

/**
 * Hilfsklasse zur Erzeugung von Beispieldaten für Quiz-Themen, Fragen und Antworten.
 * Erzeugt mehrere Themen mit jeweils mehreren Fragen und Antworten.
 */
public class FakeDataDeliverer {
    /** Liste der erzeugten Themen */
    public ArrayList<Thema> themes;

    /**
     * Erstellt einen neuen Datenlieferanten und erzeugt standardmäßig 5 Themen.
     */
    public FakeDataDeliverer() {
        super();
        createThemes(5);
    }

    /**
     * Gibt eine zufällige Frage aus den erzeugten Themen zurück.
     * @return Zufällige Frage
     */
    public Question getRandomQuestion() {
        Random random = new Random();
        int index = random.nextInt(themes.size());
        Thema thema = themes.get(index);
        index = random.nextInt(thema.getQuestions().size());
        Question que = thema.getQuestions().get(index);
        return que;
    }

    /**
     * Erzeugt eine Anzahl von Themen mit Beispieldaten.
     * @param count Anzahl der Themen
     */
    private void createThemes(int count) {
        themes = new ArrayList<Thema>();
        Thema th;
        for (int i = 0; i < count; i++) {
            th = new Thema();
            th.setId(i);
            th.setTitle("Title of thema " + i);
            th.setText("Thementest bla bla bla" + i);
            createQuestionsFor(th);
            themes.add(th);
        }
    }

    /**
     * Erzeugt Beispiel-Fragen für ein gegebenes Thema.
     * @param th Thema, für das Fragen erstellt werden
     */
    private void createQuestionsFor(Thema th) {
        Question q;
        for (int i = 0; i < 6; i++) {
            q = new Question(th);
            q.setId(i);
            q.setTitle("Title of the question " + i);
            q.setText("Text of the question " + i);
            th.addQuestion(q);
            createAnswersFor(q);
        }
    }

    /**
     * Erzeugt Beispiel-Antworten für eine Frage.
     * @param q Frage, zu der Antworten generiert werden
     */
    private void createAnswersFor(Question q) {
        Answer a;
        for (int i = 0; i < Answer.MAX_ANWERS; i++) {
            a = new Answer(q);
            a.setId(i);
            a.setText("Antwort " + i);
            a.setCorrect(i % 2 == 0);
            q.addAnswer(a);
        }
    }

    /**
     * Liefert die Liste der Themen.
     * @return Liste der Themen
     */
	public ArrayList<Thema> getThemes() {
		return themes;
	}

	/**
     * Setzt die Liste der Themen.
     * @param themes Neue Liste von Themen
     */
	public void setThemes(ArrayList<Thema> themes) {
		this.themes = themes;
	}
    
    
}
