package de.svenjerie.javaProfi._02_2_2;

public class App {

	public boolean isPrime(int n) {
		
        if (n <= 1) return false;
        
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) return false;
        }
        
        return true;
    }
}
