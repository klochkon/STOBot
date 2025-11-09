package com.bot.testTask.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.bot.testTask.service.GoogleSheetsService;

import java.io.InputStream;
import java.util.Properties;

public class PropertiesReader {
    private static final Logger log = LoggerFactory.getLogger(GoogleSheetsService.class);

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = PropertiesReader.class.getClassLoader()
                .getResourceAsStream("application.properties")) {


            if (input == null) {
                log.error("!!! FATAL: Unable to find application.properties");
                throw new RuntimeException("application.properties not found");
            }

            properties.load(input);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String get(String key) {

        String value = properties.getProperty(key);

        if (value != null && value.startsWith("${") && value.endsWith("}")) {

            String envVarName = value.substring(2, value.length() - 1);

            String envValue = System.getenv(envVarName);
            return envValue;

        }
        return value;
    }
}