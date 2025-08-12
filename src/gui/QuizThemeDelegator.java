package gui;

/**
 * Kommuniziert Aktionen im Themeneditor (z.B. speichern, löschen, neue Frage).
 */
public interface QuizThemeDelegator {
	/**
     * Wird aufgerufen, wenn ein Thema gelöscht werden soll.
     * @param themeTitle Titel des zu löschenden Themas
     */
	void onThemeDeleted(String themeTitle);
	
	/**
     * Wird aufgerufen, wenn ein Thema gespeichert wird.
     * @param themeTitle Titel des Themas
     */
	void onThemeSave(String themeTitle);
	
	/**
     * Wird aufgerufen, um eine neue Frage zu einem Thema anzulegen.
     * @param themeTitle Titel des Themas
     */
	void onNewTheme(String themeTitle);
	
		
	

}
