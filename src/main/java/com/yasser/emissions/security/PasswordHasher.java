package com.yasser.emissions.security;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Turns a password into a hash that can be checked but not turned back into the password.
// Uses PBKDF2, which comes with Java. Saved as "salt:hash".
public class PasswordHasher {

	private static final int ITERATIONS = 600000;
	private static final int KEY_LENGTH = 256;

	private PasswordHasher() {
	}

	public static String hash(String password) {
		// a random salt means two people with the same password get different hashes
		byte[] salt = new byte[16];
		new SecureRandom().nextBytes(salt);
		Base64.Encoder encoder = Base64.getEncoder();
		return encoder.encodeToString(salt) + ":" + encoder.encodeToString(calculate(password, salt));
	}

	public static boolean matches(String password, String saved) {
		String[] parts = saved.split(":");
		byte[] salt = Base64.getDecoder().decode(parts[0]);
		byte[] expected = Base64.getDecoder().decode(parts[1]);
		return MessageDigest.isEqual(expected, calculate(password, salt));
	}

	private static byte[] calculate(String password, byte[] salt) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
		} catch (Exception e) {
			throw new IllegalStateException("Could not hash the password", e);
		}
	}

}
