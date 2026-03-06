package de.svenjerie.javaProfi._02_4_2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class FirstParameterizedTest {

	
	@ParameterizedTest(name = "run (index): ''(0)'' is not empty")
	@ValueSource(strings = { "Tim", "Tom", " ", "Mike" } )
	void isNotEmpty(String value) {
		assertFalse(value.isEmpty());
	}
	
	@ParameterizedTest(name = "run (index): (0) is a prime")
	@ValueSource(ints = { 2,3,5,7 } )
	void ensureIsPrime(int value) {
		assertTrue(MathUtils.isPrime(value));
	}	
}
