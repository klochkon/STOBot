package com.bot.testTask.DAO;

import com.bot.testTask.entity.TelegramUser;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
@RequiredArgsConstructor
public class UserDao {
    public Optional<TelegramUser> findById(Long chatId) {

        try (EntityManager entityManager = EntityManagerFactoryCreator.getEntityManagerFactory().createEntityManager();) {
            return Optional.ofNullable(entityManager.find(TelegramUser.class, chatId));
        }
        catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public void save(TelegramUser user) {
        EntityManager entityManager = EntityManagerFactoryCreator.getEntityManagerFactory().createEntityManager();
        try {
            entityManager.getTransaction().begin();
            entityManager.merge(user);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) entityManager.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            entityManager.close();
        }
    }
}
