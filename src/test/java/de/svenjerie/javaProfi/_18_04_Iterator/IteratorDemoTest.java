package de.svenjerie.javaProfi._18_04_Iterator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class IteratorDemoTest {

    // Hilfsmethode – sammelt alle Elemente per for-each
    <T> List<T> zuListe(Iterable<T> iterable) {
        var liste = new ArrayList<T>();
        for (T element : iterable) {
            liste.add(element);
        }
        return liste;
    }

    // === Einzelner Knoten ===

    @Test
    @DisplayName("Blatt-Knoten iteriert nur sich selbst")
    void blattKnoten() {
        var blatt = new IteratorDemo.TreeNode<>("Allein");
        assertEquals(List.of("Allein"), zuListe(blatt));
    }

    // === Tiefensuche-Reihenfolge ===

    @Test
    @DisplayName("Tiefensuche: Wurzel → Links → Rechts")
    void tiefensuche() {
        var baum = new IteratorDemo.TreeNode<>("A", List.of(
            new IteratorDemo.TreeNode<>("B", List.of(
                new IteratorDemo.TreeNode<>("D"),
                new IteratorDemo.TreeNode<>("E")
            )),
            new IteratorDemo.TreeNode<>("C")
        ));
        //     A
        //    / \
        //   B   C
        //  / \
        // D   E

        assertEquals(List.of("A", "B", "D", "E", "C"), zuListe(baum));
    }

    // === Komplexerer Baum ===

    @Test
    @DisplayName("Drei Ebenen, mehrere Kinder pro Knoten")
    void dreiEbenen() {
        var baum = new IteratorDemo.TreeNode<>(1, List.of(
            new IteratorDemo.TreeNode<>(2, List.of(
                new IteratorDemo.TreeNode<>(4),
                new IteratorDemo.TreeNode<>(5)
            )),
            new IteratorDemo.TreeNode<>(3, List.of(
                new IteratorDemo.TreeNode<>(6)
            ))
        ));

        assertEquals(List.of(1, 2, 4, 5, 3, 6), zuListe(baum));
    }

    // === Iterator-Vertrag ===

    @Test
    @DisplayName("hasNext() gibt false wenn leer iteriert")
    void hasNextNachEnde() {
        var blatt = new IteratorDemo.TreeNode<>("X");
        Iterator<String> it = blatt.iterator();

        assertTrue(it.hasNext());
        it.next();
        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("next() wirft NoSuchElementException am Ende")
    void nextAmEnde() {
        var blatt = new IteratorDemo.TreeNode<>("X");
        Iterator<String> it = blatt.iterator();
        it.next();

        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    @DisplayName("hasNext() ist idempotent – mehrfach aufrufen ändert nichts")
    void hasNextIdempotent() {
        var baum = new IteratorDemo.TreeNode<>("A", List.of(
            new IteratorDemo.TreeNode<>("B")
        ));
        Iterator<String> it = baum.iterator();

        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        assertEquals("A", it.next());  // Immer noch erstes Element
    }

    // === Mehrere Iteratoren unabhängig ===

    @Test
    @DisplayName("Zwei Iteratoren auf gleichem Baum sind unabhängig")
    void unabhaengigeIteratoren() {
        var baum = new IteratorDemo.TreeNode<>("A", List.of(
            new IteratorDemo.TreeNode<>("B"),
            new IteratorDemo.TreeNode<>("C")
        ));

        Iterator<String> it1 = baum.iterator();
        Iterator<String> it2 = baum.iterator();

        assertEquals("A", it1.next());
        assertEquals("A", it2.next());  // Unabhängig, auch "A"
        assertEquals("B", it1.next());
        assertEquals("B", it2.next());  // Unabhängig
    }

    // === for-each funktioniert ===

    @Test
    @DisplayName("for-each kompiliert und liefert alle Elemente")
    void forEachFunktioniert() {
        var baum = new IteratorDemo.TreeNode<>("X", List.of(
            new IteratorDemo.TreeNode<>("Y"),
            new IteratorDemo.TreeNode<>("Z")
        ));

        var gesammelt = new ArrayList<String>();
        for (String s : baum) {
            gesammelt.add(s);
        }

        assertEquals(List.of("X", "Y", "Z"), gesammelt);
    }

    // === Stream-Kompatibilität ===

    @Test
    @DisplayName("Stream über Spliterator funktioniert")
    void streamKompatibel() {
        var baum = new IteratorDemo.TreeNode<>(10, List.of(
            new IteratorDemo.TreeNode<>(20),
            new IteratorDemo.TreeNode<>(30),
            new IteratorDemo.TreeNode<>(5)
        ));

        long anzahlUeber15 = StreamSupport.stream(baum.spliterator(), false)
            .filter(n -> n > 15)
            .count();

        assertEquals(2, anzahlUeber15);
    }

    // === Generischer Typ ===

    @Test
    @DisplayName("Funktioniert mit verschiedenen Typen")
    void generisch() {
        var doubleTree = new IteratorDemo.TreeNode<>(1.5, List.of(
            new IteratorDemo.TreeNode<>(2.5),
            new IteratorDemo.TreeNode<>(3.5)
        ));

        double summe = StreamSupport.stream(doubleTree.spliterator(), false)
            .mapToDouble(Double::doubleValue)
            .sum();

        assertEquals(7.5, summe, 0.001);
    }
}