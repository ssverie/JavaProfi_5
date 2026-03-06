package de.svenjerie.javaProfi._02_2_2;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class AppTest {

	@ParameterizedTest(name = "run (index): (0) is a prime")
	@ValueSource(ints = { 2,3,5,7 } )
	void ensureIsPrime(int value) {
		assertTrue(new App().isPrime(value));
	}	
}
