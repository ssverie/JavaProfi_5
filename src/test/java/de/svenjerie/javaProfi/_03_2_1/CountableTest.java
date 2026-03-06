package de.svenjerie.javaProfi._03_2_1;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests für Kapitel 3.2 - Interface + Polymorphie
 *
 * Gleicher Typ (Countable), unterschiedliches Verhalten!
 */
class CountableTest {

    // --- SimpleCounter: stoppt bei Grenzen ---

    @Test
    void simpleStopptBeiMax() {
        Countable c = new SimpleCounter(9, 0, 10);
        c.increment();  // → 10
        c.increment();  // → bleibt 10
        assertEquals(10, c.getCount());
    }

    @Test
    void simpleStopptBeiMin() {
        Countable c = new SimpleCounter(1, 0, 10);
        c.decrement();  // → 0
        c.decrement();  // → bleibt 0
        assertEquals(0, c.getCount());
    }

    // --- WrappingCounter: springt um ---

    @Test
    void wrappingSpringtVonMaxAufMin() {
        Countable c = new WrappingCounter(9, 0, 10);
        c.increment();  // → 10
        c.increment();  // → 0 (wrap!)
        assertEquals(0, c.getCount());
    }

    @Test
    void wrappingSpringtVonMinAufMax() {
        Countable c = new WrappingCounter(1, 0, 10);
        c.decrement();  // → 0
        c.decrement();  // → 10 (wrap!)
        assertEquals(10, c.getCount());
    }

    // --- Polymorphie: gleicher Code, anderes Verhalten ---

    @Test
    void polymorphieInAktion() {
        Countable simple   = new SimpleCounter(10, 0, 10);
        Countable wrapping = new WrappingCounter(10, 0, 10);

        // Gleicher Aufruf auf beiden
        simple.increment();
        wrapping.increment();

        // Unterschiedliches Ergebnis!
        assertEquals(10, simple.getCount());    // stoppt bei max
        assertEquals(0, wrapping.getCount());   // springt auf min
    }

    @Test
    void resetFunktioniertBeiBeiden() {
        Countable simple   = new SimpleCounter(5, 0, 10);
        Countable wrapping = new WrappingCounter(5, 0, 10);

        simple.reset();
        wrapping.reset();

        assertEquals(0, simple.getCount());
        assertEquals(0, wrapping.getCount());
    }
}
