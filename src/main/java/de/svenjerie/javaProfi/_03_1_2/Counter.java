package de.svenjerie.javaProfi._03_1_2;

/**
 * Kapitel 3.1.2 - Beispielentwurf: Ein Zähler
 *
 * Demonstriert: Kapselung, Konstruktor, Zustandskontrolle
 */
public class Counter {

    private int count;
    private final int min;
    private final int max;

    // Konstruktor mit Startwert und Grenzen
    public Counter(int start, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min (" + min + ") darf nicht größer als max (" + max + ") sein");
        }
        if (start < min || start > max) {
            throw new IllegalArgumentException("start (" + start + ") muss zwischen min (" + min + ") und max (" + max + ") liegen");
        }
        this.count = start;
        this.min = min;
        this.max = max;
    }

    // Einfacher Konstruktor: Zähler ab 0, kein Limit
    public Counter() {
        this(0, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public void increment() {
        if (count < max) {
            count++;
        }
    }

    public void decrement() {
        if (count > min) {
            count--;
        }
    }

    public void reset() {
        count = min;
    }

    public int getCount() {
        return count;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    @Override
    public String toString() {
        return "Counter{count=" + count + ", min=" + min + ", max=" + max + "}";
    }
}
