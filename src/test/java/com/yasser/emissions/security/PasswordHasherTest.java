package com.yasser.emissions.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordHasherTest {

	@Test
	void acceptsOnlyTheRightPassword() {
		String hash = PasswordHasher.hash("secret");

		assertTrue(PasswordHasher.matches("secret", hash));
		assertFalse(PasswordHasher.matches("Secret", hash));
	}

	@Test
	void neverSavesThePasswordItself() {
		assertFalse(PasswordHasher.hash("secret").contains("secret"));
	}

	@Test
	void samePasswordGetsDifferentHashes() {
		assertNotEquals(PasswordHasher.hash("secret"), PasswordHasher.hash("secret"));
	}

}
