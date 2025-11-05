import DAO.EntityManagerFactoryCreator;
import DAO.FeedbackDao;
import DAO.UserDao;
import config.PropertiesReader;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import service.GoogleSheetsService;
import service.OpenAIService;
import service.TrelloService;

public class Main {
    public static void main(String[] args) {
        try {
            UserDao userDao = new UserDao();
            FeedbackDao feedbackDao = new FeedbackDao();

            OpenAIService openAiService = new OpenAIService(
                    PropertiesReader.get("openai.api.key"),
                    PropertiesReader.get("openai.api.url")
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
            System.out.println("FeedbackBot successfully started!");

        } catch (Exception e) {
            System.err.println("FATAL ERROR during application startup:");
            e.printStackTrace();
        }

        Runtime.getRuntime().addShutdownHook(new Thread(EntityManagerFactoryCreator::FactoryClose));
    }
}
