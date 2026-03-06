package de.svenjerie.javaProfi._18_01_Strategy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import de.svenjerie.javaProfi._18_01_Strategy.StrategyDemo;

import static org.junit.jupiter.api.Assertions.*;

class StrategyDemoTest {

    // Strategien unter Test
    static final StrategyDemo.Rabatt KEIN_RABATT = StrategyDemo.KEIN_RABATT;
    static final StrategyDemo.Rabatt ZEHN_PROZENT = StrategyDemo.ZEHN_PROZENT;
    static final StrategyDemo.Rabatt MENGENRABATT = StrategyDemo.MENGENRABATT;

    // === Strategie: Kein Rabatt ===

    @Test
    @DisplayName("Kein Rabatt gibt immer 0 zurück")
    void keinRabatt_gibtNull() {
        assertEquals(0, KEIN_RABATT.berechne(100.0, 5));
        assertEquals(0, KEIN_RABATT.berechne(0.0, 0));
        assertEquals(0, KEIN_RABATT.berechne(999.0, 100));
    }

    // === Strategie: 10% ===

    @Test
    @DisplayName("10% Rabatt berechnet korrekt")
    void zehnProzent_berechnetKorrekt() {
        double rabatt = ZEHN_PROZENT.berechne(100.0, 2);
        assertEquals(20.0, rabatt, 0.001);
    }

    // === Strategie: Mengenrabatt ===

    @ParameterizedTest(name = "Menge {1} → Rabatt {2}% auf Preis {0}")
    @CsvSource({
        "100.0, 5,   0.05",   // ≤10: 5%
        "100.0, 10,  0.05",   // =10: noch 5%
        "100.0, 11,  0.20",   // >10: 20%
        "100.0, 50,  0.20",   // >10: 20%
    })
    @DisplayName("Mengenrabatt-Stufen")
    void mengenrabatt_stufen(double preis, int menge, double erwartetFaktor) {
        double erwartet = preis * menge * erwartetFaktor;
        assertEquals(erwartet, MENGENRABATT.berechne(preis, menge), 0.001);
    }

    // === Bestellung mit Strategie ===

    @Test
    @DisplayName("Bestellung ohne Rabatt = Preis × Menge")
    void bestellung_ohneRabatt() {
        var b = new StrategyDemo.Bestellung("Laptop", 999.0, 2);
        assertEquals(1998.0, b.gesamtpreis(KEIN_RABATT), 0.001);
    }

    @Test
    @DisplayName("Bestellung mit 10% Rabatt")
    void bestellung_zehnProzent() {
        var b = new StrategyDemo.Bestellung("Laptop", 999.0, 2);
        // Brutto: 1998, Rabatt: 199.80, Netto: 1798.20
        assertEquals(1798.20, b.gesamtpreis(ZEHN_PROZENT), 0.001);
    }

    @Test
    @DisplayName("Bestellung mit Mengenrabatt über Schwelle")
    void bestellung_mengenrabattUeberSchwelle() {
        var b = new StrategyDemo.Bestellung("Maus", 29.0, 50);
        // Brutto: 1450, Rabatt: 20% = 290, Netto: 1160
        assertEquals(1160.0, b.gesamtpreis(MENGENRABATT), 0.001);
    }

    @Test
    @DisplayName("Bestellung mit Mengenrabatt unter Schwelle")
    void bestellung_mengenrabattUnterSchwelle() {
        var b = new StrategyDemo.Bestellung("Kabel", 9.0, 5);
        // Brutto: 45, Rabatt: 5% = 2.25, Netto: 42.75
        assertEquals(42.75, b.gesamtpreis(MENGENRABATT), 0.001);
    }

    // === Ad-hoc Strategie per Lambda ===

    @Test
    @DisplayName("Ad-hoc Lambda-Strategie funktioniert")
    void adHocLambda() {
        StrategyDemo.Rabatt blackFriday = (preis, menge) -> preis * menge * 0.50;
        var b = new StrategyDemo.Bestellung("Laptop", 999.0, 2);
        assertEquals(999.0, b.gesamtpreis(blackFriday), 0.001);
    }

    // === Randfall: Menge 0 ===

    @Test
    @DisplayName("Menge 0 ergibt Gesamtpreis 0")
    void mengeNull_ergibtNull() {
        var b = new StrategyDemo.Bestellung("Luft", 100.0, 0);
        assertEquals(0.0, b.gesamtpreis(KEIN_RABATT), 0.001);
        assertEquals(0.0, b.gesamtpreis(ZEHN_PROZENT), 0.001);
    }

    // === Strategien sind austauschbar zur Laufzeit ===

    @Test
    @DisplayName("Gleiche Bestellung, verschiedene Strategien, verschiedene Preise")
    void strategienSindAustauschbar() {
        var b = new StrategyDemo.Bestellung("Monitor", 500.0, 20);

        double ohneRabatt = b.gesamtpreis(KEIN_RABATT);
        double mitZehn = b.gesamtpreis(ZEHN_PROZENT);
        double mitMenge = b.gesamtpreis(MENGENRABATT);

        // Ohne > 10% > Mengenrabatt (20% weil Menge > 10)
        assertTrue(ohneRabatt > mitZehn);
        assertTrue(mitZehn > mitMenge);

        assertEquals(10000.0, ohneRabatt, 0.001);
        assertEquals(9000.0, mitZehn, 0.001);
        assertEquals(8000.0, mitMenge, 0.001);
    }
}
