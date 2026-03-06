package de.svenjerie.javaProfi._18_05_Observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class ObserverDemoTest {

    private ObserverDemo.Boerse boerse;
    private List<ObserverDemo.Event> empfangen;
    private Consumer<ObserverDemo.Event> sammelObserver;

    @BeforeEach
    void setUp() {
        boerse = new ObserverDemo.Boerse();
        empfangen = new ArrayList<>();
        sammelObserver = empfangen::add;
        boerse.subscribe(sammelObserver);
    }

    // === Events werden zugestellt ===

    @Test
    @DisplayName("KursUpdate feuert PreisUpdate-Event")
    void kursUpdateFeuertEvent() {
        boerse.kursUpdate("AAPL", 150.0);

        assertEquals(1, empfangen.size());
        assertInstanceOf(ObserverDemo.PreisUpdate.class, empfangen.get(0));
    }

    @Test
    @DisplayName("PreisUpdate enthält korrektes Symbol und Preise")
    void preisUpdateInhalt() {
        boerse.kursUpdate("GOOG", 100.0);
        boerse.kursUpdate("GOOG", 110.0);

        var zweites = (ObserverDemo.PreisUpdate) empfangen.get(1);
        assertEquals("GOOG", zweites.symbol());
        assertEquals(100.0, zweites.alterPreis(), 0.001);
        assertEquals(110.0, zweites.neuerPreis(), 0.001);
    }

    @Test
    @DisplayName("verbinde() feuert Verbindung-Event")
    void verbindungEvent() {
        boerse.verbinde();

        assertEquals(1, empfangen.size());
        assertInstanceOf(ObserverDemo.Verbindung.class, empfangen.get(0));
        assertTrue(((ObserverDemo.Verbindung) empfangen.get(0)).verbunden());
    }

    @Test
    @DisplayName("trenne() feuert Verbindung mit false")
    void trennenEvent() {
        boerse.trenne();

        var event = (ObserverDemo.Verbindung) empfangen.get(0);
        assertFalse(event.verbunden());
    }

    // === Alarm-Logik ===

    @Test
    @DisplayName("Kleine Änderung (<5%) löst keinen Alarm aus")
    void keinAlarmBeiKleinerAenderung() {
        boerse.kursUpdate("AAPL", 100.0);
        boerse.kursUpdate("AAPL", 104.0);  // +4%

        long alarme = empfangen.stream()
            .filter(e -> e instanceof ObserverDemo.Alarm)
            .count();
        assertEquals(0, alarme);
    }

    @Test
    @DisplayName("Große Änderung (>5%) löst Alarm aus")
    void alarmBeiGrosserAenderung() {
        boerse.kursUpdate("AAPL", 100.0);
        boerse.kursUpdate("AAPL", 110.0);  // +10%

        var alarme = empfangen.stream()
            .filter(e -> e instanceof ObserverDemo.Alarm)
            .map(e -> (ObserverDemo.Alarm) e)
            .toList();

        assertEquals(1, alarme.size());
        assertEquals("AAPL", alarme.get(0).symbol());
        assertTrue(alarme.get(0).grund().contains("10"));
    }

    @Test
    @DisplayName("Erster Kurs (alter=0) löst keinen Alarm aus")
    void ersterKursKeinAlarm() {
        boerse.kursUpdate("AAPL", 150.0);

        long alarme = empfangen.stream()
            .filter(e -> e instanceof ObserverDemo.Alarm)
            .count();
        assertEquals(0, alarme);
    }

    // === Subscribe / Unsubscribe ===

    @Test
    @DisplayName("Mehrere Observer empfangen alle Events")
    void mehrereObserver() {
        var zweiterEmpfang = new ArrayList<ObserverDemo.Event>();
        boerse.subscribe(zweiterEmpfang::add);

        boerse.kursUpdate("AAPL", 100.0);

        assertEquals(1, empfangen.size());
        assertEquals(1, zweiterEmpfang.size());
    }

    @Test
    @DisplayName("Unsubscribe entfernt Observer")
    void unsubscribe() {
        boerse.unsubscribe(sammelObserver);
        boerse.kursUpdate("AAPL", 100.0);

        assertTrue(empfangen.isEmpty());
    }

    @Test
    @DisplayName("Nach Unsubscribe empfangen andere Observer weiter")
    void unsubscribeAndereWeitenEmpfangen() {
        var andererEmpfang = new ArrayList<ObserverDemo.Event>();
        boerse.subscribe(andererEmpfang::add);

        boerse.unsubscribe(sammelObserver);
        boerse.kursUpdate("AAPL", 100.0);

        assertTrue(empfangen.isEmpty());
        assertEquals(1, andererEmpfang.size());
    }

    // === Ohne Observer passiert nichts Schlimmes ===

    @Test
    @DisplayName("Ohne Observer: kursUpdate wirft keine Exception")
    void ohneObserver() {
        var leereBoerse = new ObserverDemo.Boerse();
        assertDoesNotThrow(() -> leereBoerse.kursUpdate("AAPL", 100.0));
    }

    // === Event-Reihenfolge ===

    @Test
    @DisplayName("Events kommen in der richtigen Reihenfolge an")
    void eventReihenfolge() {
        boerse.verbinde();
        boerse.kursUpdate("AAPL", 100.0);
        boerse.kursUpdate("AAPL", 200.0);  // +100% → Alarm
        boerse.trenne();

        assertEquals(5, empfangen.size());
        assertInstanceOf(ObserverDemo.Verbindung.class, empfangen.get(0));
        assertInstanceOf(ObserverDemo.PreisUpdate.class, empfangen.get(1));
        assertInstanceOf(ObserverDemo.PreisUpdate.class, empfangen.get(2));
        assertInstanceOf(ObserverDemo.Alarm.class, empfangen.get(3));
        assertInstanceOf(ObserverDemo.Verbindung.class, empfangen.get(4));
    }

    // === Sealed + Pattern Matching ===

    @Test
    @DisplayName("Pattern Matching über sealed Event-Hierarchie ist exhaustive")
    void patternMatching() {
        boerse.verbinde();
        boerse.kursUpdate("X", 100.0);
        boerse.kursUpdate("X", 200.0);

        for (var event : empfangen) {
            // Compiler garantiert: alle Fälle abgedeckt
            String typ = switch (event) {
                case ObserverDemo.PreisUpdate p -> "Preis: " + p.symbol();
                case ObserverDemo.Alarm a       -> "Alarm: " + a.grund();
                case ObserverDemo.Verbindung v  -> "Verbindung: " + v.verbunden();
            };
            assertNotNull(typ);
            assertFalse(typ.isBlank());
        }
    }
}