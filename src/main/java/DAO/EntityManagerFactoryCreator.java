package DAO;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class EntityManagerFactoryCreator {
    private static final EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("feedback-bot-pu");

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void FactoryClose() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }
}
