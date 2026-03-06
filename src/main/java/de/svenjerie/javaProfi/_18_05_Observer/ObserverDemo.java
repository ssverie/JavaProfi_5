package de.svenjerie.javaProfi._18_05_Observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class ObserverDemo {

    // Event als Record – immutable, klar strukturiert
    sealed interface Event permits PreisUpdate, Alarm, Verbindung {}

    record PreisUpdate(String symbol, double alterPreis, double neuerPreis) 
            implements Event {}
    record Alarm(String symbol, String grund) 
            implements Event {}
    record Verbindung(boolean verbunden) 
            implements Event {}

    // Das Subject – verwaltet Observer und feuert Events
    static class Boerse {
        // Consumer<Event> IST unser Observer – kein eigenes Interface nötig
        private final List<Consumer<Event>> observer = new CopyOnWriteArrayList<>();
        private final java.util.Map<String, Double> kurse = new java.util.HashMap<>();

        void subscribe(Consumer<Event> listener) {
            observer.add(listener);
        }

        void unsubscribe(Consumer<Event> listener) {
            observer.remove(listener);
        }

        private void fire(Event event) {
            observer.forEach(o -> o.accept(event));
        }

        void kursUpdate(String symbol, double neuerPreis) {
            double alter = kurse.getOrDefault(symbol, 0.0);
            kurse.put(symbol, neuerPreis);
            fire(new PreisUpdate(symbol, alter, neuerPreis));

            // Automatischer Alarm bei >5% Änderung
            if (alter > 0) {
                double aenderung = Math.abs(neuerPreis - alter) / alter;
                if (aenderung > 0.05) {
                    fire(new Alarm(symbol, 
                        "%.1f%% Änderung!".formatted(aenderung * 100)));
                }
            }
        }

        void verbinde() { fire(new Verbindung(true)); }
        void trenne()   { fire(new Verbindung(false)); }
    }

    public static void main(String[] args) {
        var boerse = new Boerse();

        // Observer 1: Logging – alle Events
        boerse.subscribe(event -> System.out.println("[LOG] " + event));

        // Observer 2: UI – nur Preise, mit Pattern Matching
        boerse.subscribe(event -> {
            if (event instanceof PreisUpdate p) {
                System.out.printf("[UI] %s: %.2f → %.2f%n", 
                    p.symbol(), p.alterPreis(), p.neuerPreis());
            }
        });

        // Observer 3: Alarm-Handler – nur Alarme
        Consumer<Event> alarmHandler = event -> {
            if (event instanceof Alarm a) {
                System.out.println("[!!! ALARM] " + a.symbol() + ": " + a.grund());
            }
        };
        boerse.subscribe(alarmHandler);

        // Events auslösen
        boerse.verbinde();
        boerse.kursUpdate("AAPL", 150.0);
        boerse.kursUpdate("AAPL", 155.0);   // +3.3%, kein Alarm
        boerse.kursUpdate("AAPL", 170.0);   // +9.7%, ALARM!

        System.out.println("\n--- Alarm-Handler abgemeldet ---");
        boerse.unsubscribe(alarmHandler);
        boerse.kursUpdate("AAPL", 130.0);   // Alarm, aber kein Handler mehr
    }
}