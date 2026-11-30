package dao;

import datasource.MariaDbJpaConnection;
import entity.Currency;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CurrencyDao {
    public List<Currency> getAllCurrencies() {
        EntityManager em = MariaDbJpaConnection.getInstance();
        return em.createQuery("SELECT c FROM Currency c ORDER BY c.id", Currency.class)
                .getResultList();
    }

    public double getExchangeRate(String abbreviation) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        Currency currency = em.createQuery(
                "SELECT c FROM Currency c WHERE c.abbreviation = :abbreviation", Currency.class)
                .setParameter("abbreviation", abbreviation)
                .getSingleResult();
        return currency.getUnitsPerEuro();
    }

    public void persist(Currency currency) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        try {
            // Start the transaction, save the object, then confirm the change.
            em.getTransaction().begin();
            em.persist(currency);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            // A failed save can leave the manager unsuitable for the next operation.
            MariaDbJpaConnection.terminate();
            throw e;
        }
    }
}
