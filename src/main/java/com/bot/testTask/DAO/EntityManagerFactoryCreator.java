package com.bot.testTask.DAO;

import com.bot.testTask.config.PropertiesReader;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class EntityManagerFactoryCreator {
    private static final EntityManagerFactory entityManagerFactory = createEntityManagerFactory();
    private static EntityManagerFactory createEntityManagerFactory() {
        Map<String, String> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.driver", PropertiesReader.get("jakarta.persistence.jdbc.driver"));
        properties.put("jakarta.persistence.jdbc.url", PropertiesReader.get("jakarta.persistence.jdbc.url"));
        properties.put("jakarta.persistence.jdbc.user", PropertiesReader.get("jakarta.persistence.jdbc.user"));
        properties.put("jakarta.persistence.jdbc.password", PropertiesReader.get("jakarta.persistence.jdbc.password"));

        properties.put("hibernate.dialect", PropertiesReader.get("hibernate.dialect"));

        properties.put("hibernate.hbm2ddl.auto", PropertiesReader.get("hibernate.hbm2ddl.auto"));
        properties.put("hibernate.show_sql", PropertiesReader.get("hibernate.show_sql"));
        properties.put("hibernate.format_sql", PropertiesReader.get("hibernate.format_sql"));

        return Persistence.createEntityManagerFactory("feedback-bot-pu", properties);
    }
    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void FactoryClose() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }
}
