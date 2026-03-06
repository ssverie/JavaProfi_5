package de.svenjerie.javaProfi._18_04_Iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.StreamSupport;

public class IteratorDemo {

    // Ein Baum-Knoten – kann Kinder haben
    record TreeNode<T>(T wert, List<TreeNode<T>> kinder) 
            implements Iterable<T> {

        TreeNode(T wert) { this(wert, List.of()); }

        // Iterable implementieren → for-each funktioniert
        @Override
        public Iterator<T> iterator() {
            return new DepthFirstIterator<>(this);
        }
    }

    // Der eigentliche Iterator – Tiefensuche
    static class DepthFirstIterator<T> implements Iterator<T> {
        private final Deque<TreeNode<T>> stack = new ArrayDeque<>();

        DepthFirstIterator(TreeNode<T> wurzel) {
            stack.push(wurzel);
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public T next() {
            if (!hasNext()) throw new NoSuchElementException();
            TreeNode<T> aktuell = stack.pop();
            // Kinder in umgekehrter Reihenfolge pushen → links zuerst
            var kinder = aktuell.kinder();
            for (int i = kinder.size() - 1; i >= 0; i--) {
                stack.push(kinder.get(i));
            }
            return aktuell.wert();
        }
    }

    public static void main(String[] args) {
        // Baum aufbauen:
        //        Firma
        //       /     \
        //    Dev       Sales
        //   / | \        |
        //  FE BE  QA   Account
        var baum = new TreeNode<>("Firma", List.of(
            new TreeNode<>("Dev", List.of(
                new TreeNode<>("Frontend"),
                new TreeNode<>("Backend"),
                new TreeNode<>("QA")
            )),
            new TreeNode<>("Sales", List.of(
                new TreeNode<>("Account Management")
            ))
        ));

        // for-each – funktioniert weil Iterable implementiert
        System.out.println("=== for-each ===");
        for (String abteilung : baum) {
            System.out.println("  " + abteilung);
        }

        // Stream – über Spliterator aus Iterable
        System.out.println("=== Stream: nur 3+ Wörter ===");
        StreamSupport.stream(baum.spliterator(), false)
            .filter(s -> s.split(" ").length >= 2)
            .forEach(s -> System.out.println("  " + s));

        // Manuell mit Iterator
        System.out.println("=== Manuell ===");
        Iterator<String> it = baum.iterator();
        while (it.hasNext()) {
            System.out.println("  → " + it.next());
        }
    }
}
