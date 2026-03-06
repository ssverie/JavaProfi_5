package de.svenjerie.javaProfi._03_2_1;

/**
 * Einfacher Zähler: stoppt bei min/max.
 * Wie unser Counter aus 3.1.2, aber jetzt mit Interface.
 */
public class SimpleCounter implements Countable {

    private int count;
    private final int min;
    private final int max;

    public SimpleCounter(int start, int min, int max) {
        this.count = start;
        this.min = min;
        this.max = max;
    }

    @Override
    public void increment() {
        if (count < max) {
            count++;
        }
    }

    @Override
    public void decrement() {
        if (count > min) {
            count--;
        }
    }

    @Override
    public int getCount() {
        return count;
    }

    @Override
    public void reset() {
        count = min;
    }

    @Override
    public String toString() {
        return "SimpleCounter{count=" + count + "}";
    }
}
