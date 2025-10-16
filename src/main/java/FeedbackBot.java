import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class FeedbackBot extends TelegramLongPollingBot {

    // Цей метод викликається, коли бот отримує нове повідомлення (Update)
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            System.out.println("New message from chat " + chatId + ": " + messageText);

            // Поки що просто відповідаємо те ж саме
            SendMessage message = new SendMessage();
            message.setChatId(chatId);
            message.setText("You said: " + messageText);

            try {
                execute(message); // Надсилаємо відповідь
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }

    // Повертаємо ім'я бота, яке ми вказали в @BotFather
    @Override
    public String getBotUsername() {
        // Потрібно буде завантажити з properties
        return "YourBotUsername";
    }

    // Повертаємо токен бота
    @Override
    public String getBotToken() {
        // Потрібно буде завантажити з properties
        return "YOUR_TELEGRAM_BOT_TOKEN";
    }
}