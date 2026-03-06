package de.svenjerie.javaProfi._18_01_Strategy;

import java.util.List;

public class StrategyDemo {

    // Das "Strategy-Interface" – ein simples Functional Interface
    @FunctionalInterface
    interface Rabatt {
        double berechne(double preis, int menge);
    }

    // Fertige Strategien als Konstanten
    static final Rabatt KEIN_RABATT = (preis, menge) -> 0;
    static final Rabatt ZEHN_PROZENT = (preis, menge) -> preis * menge * 0.10;
    static final Rabatt MENGENRABATT = (preis, menge) -> menge > 10 
            ? preis * menge * 0.20 
            : preis * menge * 0.05;

    // Record statt Klasse – immutable, kompakt
    record Bestellung(String produkt, double preis, int menge) {
        
        double gesamtpreis(Rabatt strategie) {
            double brutto = preis * menge;
            double rabatt = strategie.berechne(preis, menge);
            return brutto - rabatt;
        }
    }

    public static void main(String[] args) {
        var bestellungen = List.of(
            new Bestellung("Laptop", 999.0, 2),
            new Bestellung("Maus", 29.0, 50),
            new Bestellung("Kabel", 9.0, 5)
        );

        System.out.println("=== Kein Rabatt ===");
        bestellungen.forEach(b -> 
            System.out.printf("  %s: %.2f€%n", b.produkt(), b.gesamtpreis(KEIN_RABATT)));

        System.out.println("=== 10% Rabatt ===");
        bestellungen.forEach(b -> 
            System.out.printf("  %s: %.2f€%n", b.produkt(), b.gesamtpreis(ZEHN_PROZENT)));

        System.out.println("=== Mengenrabatt ===");
        bestellungen.forEach(b -> 
            System.out.printf("  %s: %.2f€%n", b.produkt(), b.gesamtpreis(MENGENRABATT)));

        System.out.println("=== Ad-hoc Lambda: 50% auf alles ===");
        Rabatt blackFriday = (preis, menge) -> preis * menge * 0.50;
        bestellungen.forEach(b -> 
            System.out.printf("  %s: %.2f€%n", b.produkt(), b.gesamtpreis(blackFriday)));
    }
}
