package de.svenjerie.javaProfi._18_03_FactoryMethod;

import java.util.List;

public class FactoryMethodDemo {

    // Sealed Interface – nur diese Typen existieren
    sealed interface Benachrichtigung permits Email, Sms, Push {
        String empfaenger();
        String inhalt();
        String sende();
    }

    record Email(String empfaenger, String betreff, String inhalt) 
            implements Benachrichtigung {
        public String sende() {
            return "EMAIL an %s: [%s] %s".formatted(empfaenger, betreff, inhalt);
        }
    }

    record Sms(String empfaenger, String inhalt) 
            implements Benachrichtigung {
        public String sende() {
            return "SMS an %s: %s".formatted(empfaenger, inhalt);
        }
    }

    record Push(String empfaenger, String inhalt, String app) 
            implements Benachrichtigung {
        public String sende() {
            return "PUSH [%s] an %s: %s".formatted(app, empfaenger, inhalt);
        }
    }

    // === Die Factory Method ===
    static Benachrichtigung erstelle(String kanal, String empfaenger, String inhalt) {
        return switch (kanal.toLowerCase()) {
            case "email" -> new Email(empfaenger, "Benachrichtigung", inhalt);
            case "sms"   -> new Sms(empfaenger, inhalt);
            case "push"  -> new Push(empfaenger, inhalt, "MeineApp");
            default      -> throw new IllegalArgumentException(
                                "Unbekannter Kanal: " + kanal);
        };
    }

    // === Überladene Factories für Spezialfälle ===
    static Benachrichtigung email(String empfaenger, String betreff, String inhalt) {
        return new Email(empfaenger, betreff, inhalt);
    }

    static Benachrichtigung dringend(String empfaenger, String inhalt) {
        // Factory entscheidet: dringend = SMS + Push gleichzeitig? 
        // Hier vereinfacht: SMS für dringend
        return new Sms(empfaenger, "DRINGEND: " + inhalt);
    }

    public static void main(String[] args) {
        // Factory Method – Caller kennt keine konkreten Klassen
        var nachrichten = List.of(
            erstelle("email", "sven@example.com", "Dein Paket ist da"),
            erstelle("sms", "+49170123456", "Code: 4711"),
            erstelle("push", "sven_id", "Neue Nachricht"),
            dringend("+49170123456", "Server down!")
        );

        // Pattern Matching – sealed macht switch exhaustive
        for (var n : nachrichten) {
            System.out.println(n.sende());

            // Falls du je nach Typ unterschiedlich reagieren willst:
            String typ = switch (n) {
                case Email e  -> "Mail an " + e.betreff();
                case Sms s    -> "SMS (" + s.inhalt().length() + " Zeichen)";
                case Push p   -> "Push via " + p.app();
            };
            System.out.println("  → " + typ);
        }
    }
}
