package com.yasser.emissions.dao;

import java.util.Collection;
import java.util.List;

import javax.persistence.EntityManager;

import com.yasser.emissions.model.Emission;

public class EmissionDAO {

	public void persist(Emission emission) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			em.persist(emission);
			em.getTransaction().commit();
		} finally {
			em.close();
		}
	}

	// One transaction for the whole list, so either everything is saved or nothing is
	public void persistAll(Collection<Emission> emissions) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			for (Emission emission : emissions) {
				em.persist(emission);
			}
			em.getTransaction().commit();
		} finally {
			em.close();
		}
	}

	public Emission merge(Emission emission) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			Emission updated = em.merge(emission);
			em.getTransaction().commit();
			return updated;
		} finally {
			em.close();
		}
	}

	public void remove(Emission emission) {
		EntityManager em = Database.createEntityManager();
		try {
			em.getTransaction().begin();
			em.remove(em.merge(emission));
			em.getTransaction().commit();
		} finally {
			em.close();
		}
	}

	public List<Emission> getAllEmissions() {
		EntityManager em = Database.createEntityManager();
		try {
			return em.createQuery("SELECT e FROM Emission e", Emission.class).getResultList();
		} finally {
			em.close();
		}
	}

	public List<Emission> getEmissionsByCategory(String category) {
		EntityManager em = Database.createEntityManager();
		try {
			return em.createQuery("SELECT e FROM Emission e WHERE e.category = :category", Emission.class)
					.setParameter("category", category).getResultList();
		} finally {
			em.close();
		}
	}

	// Returns null if there is no emission with this id
	public Emission getEmissionById(int emissionId) {
		EntityManager em = Database.createEntityManager();
		try {
			return em.find(Emission.class, emissionId);
		} finally {
			em.close();
		}
	}

}
