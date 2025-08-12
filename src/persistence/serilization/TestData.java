package persistence.serilization;

import java.util.ArrayList;

/**
 * TestData-Klasse für die Serialization-Ebene.
 * VOLLSTÄNDIG DEAKTIVIERT - keine quizlogic-Abhängigkeiten!
 * Gibt nur leere Listen zurück.
 */
public class TestData {

    /**
     * Gibt eine leere Liste zurück.
     * KEINE AUTOMATISCHE TESTDATEN-ERSTELLUNG MEHR!
     * NUR NOCH SERIALIZATION-EBENE!
     */
    public ArrayList getData() {
        System.out.println("TestData.getData() - Serialization-Ebene: Gibt leere Liste zurück (KEINE quizlogic Daten!)");
        
        // *** NUR NOCH SERIALIZATION-EBENE: LEERE LISTE ***
        return new ArrayList<>();
    }
}
