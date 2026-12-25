package com.yasser.emissions.dao;

import java.util.List;

import javax.persistence.EntityManager;

import com.yasser.emissions.model.AppUser;

public class AppUserDAO {

	public void persist(AppUser user) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(user);
			em.getTransaction().commit();
		} finally {
			em.close();
		}
	}

	public AppUser merge(AppUser user) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			AppUser updated = em.merge(user);
			em.getTransaction().commit();
			return updated;
		} finally {
			em.close();
		}
	}

	public void remove(AppUser user) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			em.remove(em.merge(user));
			em.getTransaction().commit();
		} finally {
			em.close();
		}
	}

	// Returns null if nobody has this username
	public AppUser getUserByName(String username) {
		EntityManager em = Database.createEntityManager();
		try {
			List<AppUser> users = em
					.createQuery("SELECT u FROM AppUser u WHERE u.username = :username", AppUser.class)
					.setParameter("username", username).getResultList();
			return users.isEmpty() ? null : users.get(0);
		} finally {
			em.close();
		}
	}

}
