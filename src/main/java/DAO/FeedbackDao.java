package DAO;

import entity.FeedbackEntity;
import jakarta.persistence.EntityManager;
import lombok.Builder;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class FeedbackDao {
    public void save(FeedbackEntity feedback) {
        EntityManager entityManager = EntityManagerFactoryCreator.getEntityManagerFactory().createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.persist(feedback);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) entityManager.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
    }
}