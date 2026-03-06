package de.svenjerie.javaProfi._18_03_FactoryMethod;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FactoryMethodDemoTest {

    // === Factory erzeugt richtigen Typ ===

    @Test
    @DisplayName("'email' erzeugt Email-Instanz")
    void emailKanal() {
        var result = FactoryMethodDemo.erstelle("email", "a@b.com", "Hallo");
        assertInstanceOf(FactoryMethodDemo.Email.class, result);
    }

    @Test
    @DisplayName("'sms' erzeugt Sms-Instanz")
    void smsKanal() {
        var result = FactoryMethodDemo.erstelle("sms", "+49123", "Hi");
        assertInstanceOf(FactoryMethodDemo.Sms.class, result);
    }

    @Test
    @DisplayName("'push' erzeugt Push-Instanz")
    void pushKanal() {
        var result = FactoryMethodDemo.erstelle("push", "user1", "Ping");
        assertInstanceOf(FactoryMethodDemo.Push.class, result);
    }

    // === Case-Insensitive ===

    @ParameterizedTest(name = "Kanal \"{0}\" wird erkannt")
    @ValueSource(strings = {"email", "EMAIL", "Email", "eMaIl"})
    @DisplayName("Factory ist case-insensitive")
    void caseInsensitive(String kanal) {
        var result = FactoryMethodDemo.erstelle(kanal, "a@b.com", "Hi");
        assertInstanceOf(FactoryMethodDemo.Email.class, result);
    }

    // === Unbekannter Kanal ===

    @Test
    @DisplayName("Unbekannter Kanal wirft Exception")
    void unbekannterKanal() {
        var ex = assertThrows(IllegalArgumentException.class, () ->
            FactoryMethodDemo.erstelle("fax", "123", "Hi"));
        assertTrue(ex.getMessage().contains("fax"));
    }

    // === Daten werden korrekt durchgereicht ===

    @Test
    @DisplayName("Email enthält alle Felder")
    void emailFelder() {
        var email = (FactoryMethodDemo.Email) 
            FactoryMethodDemo.erstelle("email", "sven@test.de", "Inhalt");

        assertEquals("sven@test.de", email.empfaenger());
        assertEquals("Benachrichtigung", email.betreff());  // Default-Betreff
        assertEquals("Inhalt", email.inhalt());
    }

    @Test
    @DisplayName("SMS enthält Empfänger und Inhalt")
    void smsFelder() {
        var sms = (FactoryMethodDemo.Sms)
            FactoryMethodDemo.erstelle("sms", "+49170", "Code: 1234");

        assertEquals("+49170", sms.empfaenger());
        assertEquals("Code: 1234", sms.inhalt());
    }

    @Test
    @DisplayName("Push enthält Default-App")
    void pushFelder() {
        var push = (FactoryMethodDemo.Push)
            FactoryMethodDemo.erstelle("push", "user42", "Nachricht");

        assertEquals("user42", push.empfaenger());
        assertEquals("Nachricht", push.inhalt());
        assertEquals("MeineApp", push.app());
    }

    // === Spezialisierte Factories ===

    @Test
    @DisplayName("email() Factory erlaubt eigenen Betreff")
    void emailFactory() {
        var email = (FactoryMethodDemo.Email) 
            FactoryMethodDemo.email("a@b.com", "Wichtig!", "Text");

        assertEquals("Wichtig!", email.betreff());
    }

    @Test
    @DisplayName("dringend() erzeugt SMS mit Präfix")
    void dringendFactory() {
        var sms = (FactoryMethodDemo.Sms) 
            FactoryMethodDemo.dringend("+49170", "Server down");

        assertInstanceOf(FactoryMethodDemo.Sms.class, sms);
        assertTrue(sms.inhalt().startsWith("DRINGEND:"));
        assertTrue(sms.inhalt().contains("Server down"));
    }

    // === sende() gibt formatierten String zurück ===

    @Test
    @DisplayName("Email.sende() formatiert korrekt")
    void emailSende() {
        var email = new FactoryMethodDemo.Email("a@b.com", "Test", "Hallo");
        assertEquals("EMAIL an a@b.com: [Test] Hallo", email.sende());
    }

    @Test
    @DisplayName("Sms.sende() formatiert korrekt")
    void smsSende() {
        var sms = new FactoryMethodDemo.Sms("+49170", "Hi");
        assertEquals("SMS an +49170: Hi", sms.sende());
    }

    @Test
    @DisplayName("Push.sende() formatiert korrekt")
    void pushSende() {
        var push = new FactoryMethodDemo.Push("user1", "Ping", "MyApp");
        assertEquals("PUSH [MyApp] an user1: Ping", push.sende());
    }

    // === Polymorphie: Alle verhalten sich als Benachrichtigung ===

    @Test
    @DisplayName("Alle Typen sind Benachrichtigung mit empfaenger() und inhalt()")
    void polymorphie() {
        var alle = java.util.List.of(
            FactoryMethodDemo.erstelle("email", "a@b.com", "E"),
            FactoryMethodDemo.erstelle("sms", "+49170", "S"),
            FactoryMethodDemo.erstelle("push", "user1", "P")
        );

        for (var n : alle) {
            assertNotNull(n.empfaenger());
            assertNotNull(n.inhalt());
            assertNotNull(n.sende());
            assertFalse(n.sende().isBlank());
        }
    }
}