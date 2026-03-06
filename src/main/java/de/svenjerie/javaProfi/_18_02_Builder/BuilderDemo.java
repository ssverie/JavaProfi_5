package de.svenjerie.javaProfi._18_02_Builder;

import java.util.ArrayList;
import java.util.List;

public class BuilderDemo {

    record HttpRequest(
        String method,
        String url,
        List<String> headers,
        String body,
        int timeoutSeconds,
        boolean followRedirects
    ) {
        // Kompakter Konstruktor – Validierung im Record
        HttpRequest {
            if (method == null || method.isBlank()) 
                throw new IllegalArgumentException("Method darf nicht leer sein");
            if (url == null || url.isBlank()) 
                throw new IllegalArgumentException("URL darf nicht leer sein");
            headers = List.copyOf(headers);  // Immutable machen
        }

        static Builder builder(String method, String url) {
            return new Builder(method, url);
        }

        static Builder get(String url) { return builder("GET", url); }
        static Builder post(String url) { return builder("POST", url); }

        static class Builder {
            private final String method;
            private final String url;
            private final List<String> headers = new ArrayList<>();
            private String body = "";
            private int timeoutSeconds = 30;
            private boolean followRedirects = true;

            private Builder(String method, String url) {
                this.method = method;
                this.url = url;
            }

            Builder header(String name, String value) {
                headers.add(name + ": " + value);
                return this;
            }

            Builder body(String body) {
                this.body = body;
                return this;
            }

            Builder timeout(int seconds) {
                this.timeoutSeconds = seconds;
                return this;
            }

            Builder noRedirects() {
                this.followRedirects = false;
                return this;
            }

            HttpRequest build() {
                return new HttpRequest(method, url, headers, body, 
                    timeoutSeconds, followRedirects);
            }
        }
    }

    public static void main(String[] args) {
        // Minimaler Request – nur Pflichtfelder
        var simple = HttpRequest.get("https://api.example.com/users")
            .build();
        System.out.println(simple);

        // Voller Request – alles konfiguriert
        var full = HttpRequest.post("https://api.example.com/users")
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer abc123")
            .body("""
                {"name": "Sven", "alter": 30}
                """)
            .timeout(10)
            .noRedirects()
            .build();
        System.out.println(full);

        // Fluent – liest sich wie ein Satz
        var request = HttpRequest.get("https://example.com")
            .header("Accept", "text/html")
            .timeout(5)
            .build();
        System.out.println(request);
    }
}