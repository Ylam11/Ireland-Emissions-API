package com.yasser.emissions.dao;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

// One EntityManagerFactory shared by every DAO.
// The login comes from environment variables, so it is never in the code.
public class Database {

	private static EntityManagerFactory emf;

	private Database() {
	}

	public static synchronized EntityManager createEntityManager() {
		if (emf == null) {
			Map<String, String> settings = new HashMap<>();
			settings.put("javax.persistence.jdbc.url",
					getSetting("DB_URL", "jdbc:mysql://localhost:3306/emissions?serverTimezone=UTC"));
			settings.put("javax.persistence.jdbc.user", getSetting("DB_USER", "root"));
			settings.put("javax.persistence.jdbc.password", getSetting("DB_PASSWORD", ""));
			emf = Persistence.createEntityManagerFactory("emissions", settings);
		}
		return emf.createEntityManager();
	}

	private static String getSetting(String name, String defaultValue) {
		String value = System.getenv(name);
		return value == null ? defaultValue : value;
	}

}
