package de.svenjerie.javaProfi._18_02_Builder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

class BuilderDemoTest {

    // === Pflichtfelder ===

    @Test
    @DisplayName("Minimaler GET-Request hat korrekte Defaults")
    void minimalerRequest() {
        var request = BuilderDemo.HttpRequest.get("https://example.com").build();

        assertEquals("GET", request.method());
        assertEquals("https://example.com", request.url());
        assertTrue(request.headers().isEmpty());
        assertEquals("", request.body());
        assertEquals(30, request.timeoutSeconds());
        assertTrue(request.followRedirects());
    }

    @Test
    @DisplayName("POST-Factory setzt Methode korrekt")
    void postFactory() {
        var request = BuilderDemo.HttpRequest.post("https://example.com").build();
        assertEquals("POST", request.method());
    }

    // === Optionale Felder ===

    @Test
    @DisplayName("Header werden korrekt hinzugefügt")
    void headerHinzufuegen() {
        var request = BuilderDemo.HttpRequest.get("https://example.com")
            .header("Accept", "application/json")
            .header("Authorization", "Bearer xyz")
            .build();

        assertEquals(2, request.headers().size());
        assertEquals("Accept: application/json", request.headers().get(0));
        assertEquals("Authorization: Bearer xyz", request.headers().get(1));
    }

    @Test
    @DisplayName("Body wird gesetzt")
    void bodySetzten() {
        var request = BuilderDemo.HttpRequest.post("https://example.com")
            .body("{\"name\":\"Sven\"}")
            .build();

        assertEquals("{\"name\":\"Sven\"}", request.body());
    }

    @Test
    @DisplayName("Timeout überschreibt Default")
    void timeoutUeberschreiben() {
        var request = BuilderDemo.HttpRequest.get("https://example.com")
            .timeout(5)
            .build();

        assertEquals(5, request.timeoutSeconds());
    }

    @Test
    @DisplayName("noRedirects setzt Flag auf false")
    void noRedirects() {
        var request = BuilderDemo.HttpRequest.get("https://example.com")
            .noRedirects()
            .build();

        assertFalse(request.followRedirects());
    }

    // === Immutability ===

    @Test
    @DisplayName("Headers-Liste ist immutable nach build")
    void headersImmutable() {
        var request = BuilderDemo.HttpRequest.get("https://example.com")
            .header("Accept", "text/html")
            .build();

        assertThrows(UnsupportedOperationException.class, () ->
            request.headers().add("Illegal: header"));
    }

    // === Validierung ===

    @Test
    @DisplayName("Leere Methode wirft Exception")
    void leereMethode() {
        assertThrows(IllegalArgumentException.class, () ->
            BuilderDemo.HttpRequest.builder("", "https://example.com").build());
    }

    @Test
    @DisplayName("Null-URL wirft Exception")
    void nullUrl() {
        assertThrows(IllegalArgumentException.class, () ->
            BuilderDemo.HttpRequest.builder("GET", null).build());
    }

    @Test
    @DisplayName("Leere URL wirft Exception")
    void leereUrl() {
        assertThrows(IllegalArgumentException.class, () ->
            BuilderDemo.HttpRequest.get("  ").build());
    }

    // === Fluent API – Builder gibt sich selbst zurück ===

    @Test
    @DisplayName("Alle Builder-Methoden sind chainable")
    void fluentChaining() {
        // Wenn das compiliert und läuft, funktioniert Chaining
        var request = BuilderDemo.HttpRequest.post("https://api.example.com")
            .header("A", "1")
            .header("B", "2")
            .body("data")
            .timeout(10)
            .noRedirects()
            .build();

        assertNotNull(request);
        assertEquals("POST", request.method());
        assertEquals(2, request.headers().size());
        assertEquals("data", request.body());
        assertEquals(10, request.timeoutSeconds());
        assertFalse(request.followRedirects());
    }

    // === Mehrfach bauen vom selben Builder ===

    @Test
    @DisplayName("Builder kann mehrere Requests erzeugen")
    void mehrfachBauen() {
        var builder = BuilderDemo.HttpRequest.get("https://example.com")
            .header("Accept", "application/json");

        var request1 = builder.timeout(5).build();
        var request2 = builder.timeout(10).build();

        // Beide existieren unabhängig
        assertNotNull(request1);
        assertNotNull(request2);
    }
}