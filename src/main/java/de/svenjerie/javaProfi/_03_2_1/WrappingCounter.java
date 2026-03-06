package de.svenjerie.javaProfi._03_2_1;

/**
 * Umlaufender Zähler: springt bei max zurück auf min (und umgekehrt).
 * Wie ein Uhr-Zeiger: nach 12 kommt wieder 1.
 */
public class WrappingCounter implements Countable {

    private int count;
    private final int min;
    private final int max;

    public WrappingCounter(int start, int min, int max) {
        this.count = start;
        this.min = min;
        this.max = max;
    }

    @Override
    public void increment() {
        if (count < max) {
            count++;
        } else {
            count = min;  // Wrap: max → zurück auf min
        }
    }

    @Override
    public void decrement() {
        if (count > min) {
            count--;
        } else {
            count = max;  // Wrap: min → zurück auf max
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
        return "WrappingCounter{count=" + count + "}";
    }
}
