package de.svenjerie.javaProfi._03_2_1;

/**
 * Kapitel 3.2.1 - Interface (Schnittstelle)
 *
 * Vertrag: Jede Implementierung MUSS diese Methoden haben.
 */
public interface Countable {

    void increment();
    void decrement();
    int getCount();
    void reset();
}
