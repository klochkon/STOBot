package com.bot.testTask;

import com.bot.testTask.DAO.EntityManagerFactoryCreator;
import com.bot.testTask.DAO.FeedbackDao;
import com.bot.testTask.DAO.UserDao;
import com.bot.testTask.config.PropertiesReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import com.bot.testTask.service.GoogleSheetsService;
import com.bot.testTask.service.OpenAIService;
import com.bot.testTask.service.TrelloService;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(GoogleSheetsService.class);

    public static void main(String[] args) {
        try {
            UserDao userDao = new UserDao();
            FeedbackDao feedbackDao = new FeedbackDao();

            OpenAIService openAiService = new OpenAIService(
                    PropertiesReader.get("openai.api.key"),
                    PropertiesReader.get("openai.api.url"),
                    PropertiesReader.get("openai.prompt.template")
            );

            TrelloService trelloService = new TrelloService(
                    PropertiesReader.get("trello.api.key"),
                    PropertiesReader.get("trello.api.token"),
                    PropertiesReader.get("trello.list.id.critical"),
                    PropertiesReader.get("trello.api.url")
            );

            GoogleSheetsService googleSheetsService = new GoogleSheetsService(
                    PropertiesReader.get("google.sheets.spreadsheet.id"),
                    PropertiesReader.get("google.sheets.range")
            );


            FeedbackBot bot = new FeedbackBot(
                    PropertiesReader.get("telegram.bot.token"),
                    userDao,
                    feedbackDao,
                    openAiService,
                    trelloService,
                    googleSheetsService
            );

            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(bot);
            log.info("com.bot.testTask.FeedbackBot successfully started!");

        } catch (Exception e) {
            log.error("FATAL ERROR during application startup:");
            e.printStackTrace();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(EntityManagerFactoryCreator::FactoryClose));
    }
}
