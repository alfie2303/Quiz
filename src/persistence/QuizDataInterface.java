package persistence;

import java.util.ArrayList;

import persistence.serilization.Answer;
import persistence.serilization.Question;
import persistence.serilization.Thema;

/**
 * Schnittstellen-Definition für Datenzugriffe auf Quizdaten.
 * Nur Persistence-Ebene, keine quizlogic-Abhängigkeiten!
 */
public interface QuizDataInterface {

    /**
     * Liefert eine Zufallsfrage zu gegebener ID.
     * @param id Frage-ID
     * @return Zufällige Frage
     */
    public Question getRandomQuestion(int id);

    /**
     * Liefert alle verfügbaren Themen.
     * @return Liste aller Themen (ArrayList)
     */
    public ArrayList<Thema> getAllThemes();

    /**
     * Liefert alle Fragen zu einem bestimmten Thema.
     * @param th Thema, zu dem die Fragen gehören
     * @return Liste der Fragen (ArrayList)
     */
    public ArrayList<Question> getQuestionsFor(Thema th);

    /**
     * Liefert alle Antworten zu einer bestimmten Frage.
     * @param q Frage
     * @return Liste der Antworten (ArrayList)
     */
    public ArrayList<Answer> getAnswerFor(Question q);

    /**
     * Speichert ein Thema.
     * @param th Zu speicherndes Thema
     * @return Ergebnis-String, z.B. Erfolg oder Fehlermeldung
     */
    public String saveTheme(Thema th);

    /**
     * Löscht ein Thema.
     * @param th Zu löschendes Thema
     * @return Ergebnis-String
     */
    public String deleteTheme(Thema th);

    /**
     * Speichert eine Frage.
     * @param q Zu speichernde Frage
     * @return Ergebnis-String
     */
    public String saveQuestion(Question q);

    /**
     * Löscht eine Frage.
     * @param q Zu löschende Frage
     * @return Ergebnis-String
     */
    public String deleteQuestion(Question q);
}
