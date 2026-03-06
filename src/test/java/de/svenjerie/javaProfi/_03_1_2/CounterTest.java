package de.svenjerie.javaProfi._03_1_2;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tests für den Counter (Kapitel 3.1.2)
 */
class CounterTest {

    @Test
    void defaultCounterStartsBeiNull() {
        Counter c = new Counter();
        assertEquals(0, c.getCount());
    }

    @Test
    void incrementErhoehtUmEins() {
        Counter c = new Counter();
        c.increment();
        c.increment();
        c.increment();
        assertEquals(3, c.getCount());
    }

    @Test
    void decrementVerringertUmEins() {
        Counter c = new Counter(5, 0, 10);
        c.decrement();
        c.decrement();
        assertEquals(3, c.getCount());
    }

    @Test
    void incrementStopptBeiMax() {
        Counter c = new Counter(9, 0, 10);
        c.increment();  // → 10
        c.increment();  // → bleibt 10 (max erreicht)
        assertEquals(10, c.getCount());
    }

    @Test
    void decrementStopptBeiMin() {
        Counter c = new Counter(1, 0, 10);
        c.decrement();  // → 0
        c.decrement();  // → bleibt 0 (min erreicht)
        assertEquals(0, c.getCount());
    }

    @Test
    void resetSetztAufMin() {
        Counter c = new Counter(5, 0, 10);
        c.reset();
        assertEquals(0, c.getCount());
    }

    @Test
    void ungueltigerStartWirftException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Counter(20, 0, 10);  // 20 liegt außerhalb 0-10
        });
    }

    @Test
    void minGroesserMaxWirftException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Counter(5, 10, 0);  // min=10 > max=0
        });
    }

    @Test
    void toStringZeigtZustand() {
        Counter c = new Counter(5, 0, 10);
        assertEquals("Counter{count=5, min=0, max=10}", c.toString());
    }
}
