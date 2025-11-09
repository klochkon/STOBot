package com.bot.testTask;

import com.bot.testTask.DAO.FeedbackDao;
import com.bot.testTask.DAO.UserDao;
import com.bot.testTask.DTO.AnalysisResultDTO;
import com.bot.testTask.Enums.FeedbackMood;
import com.bot.testTask.config.PropertiesReader;
import com.bot.testTask.entity.FeedbackEntity;
import com.bot.testTask.entity.TelegramUser;
import lombok.RequiredArgsConstructor;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import com.bot.testTask.service.GoogleSheetsService;
import com.bot.testTask.service.OpenAIService;
import com.bot.testTask.service.TrelloService;


import static com.bot.testTask.Enums.ConversationState.*;


@RequiredArgsConstructor
public class FeedbackBot extends TelegramLongPollingBot {
    private final String botToken;
    private final UserDao userDao;
    private final FeedbackDao feedbackDao;
    private final OpenAIService openAIService;
    private final TrelloService trelloService;
    private final GoogleSheetsService googleSheetsService;

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            TelegramUser user = userDao.findById(chatId).orElseGet(() -> {
                TelegramUser newUser = new TelegramUser();
                newUser.setChatId(chatId);
                newUser.setConversationState(AWAITING_ROLE);
                userDao.save(newUser);
                return newUser;
            });

            if (messageText.equals("/start")) {
                SendMessage message = new SendMessage();
                message.setChatId(chatId);
                switch (user.getConversationState()) {
                    case AWAITING_ROLE -> {
                        message.setText("Welcome! Please type your role)");
                    }
                    case AWAITING_BRANCH -> {
                        message.setText("Fine! Now please type your branch)");
                    }
                    case CONVERSATION_STARTED -> {
                        message.setText("Welcome back! Enter feedback, please)");
                    }
                }
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    e.printStackTrace();
                }
            }

            else {
                switch (user.getConversationState()) {
                    case AWAITING_ROLE -> {
                        user.setRole(messageText);
                        user.setConversationState(AWAITING_BRANCH);
                        userDao.save(user);

                        SendMessage message = new SendMessage();
                        message.setChatId(chatId);
                        message.setText("Great! Now please type your branch)");
                        try {
                            execute(message);
                        } catch (TelegramApiException e) {
                            e.printStackTrace();
                        }
                    }
                    case AWAITING_BRANCH -> {
                        user.setBranch(messageText);
                        user.setConversationState(CONVERSATION_STARTED);
                        userDao.save(user);

                        SendMessage message = new SendMessage();
                        message.setChatId(chatId);
                        message.setText("Awesome! Now you can enter your feedback)");
                        try {
                            execute(message);
                        } catch (TelegramApiException e) {
                            e.printStackTrace();
                        }
                    }
                    case CONVERSATION_STARTED -> {
                        try {
                            // I exceeded my current quota for free tries OpenAI API))
                          //  AnalysisResultDTO analysisResult = openAIService.analysisFeedback(messageText);
                            AnalysisResultDTO analysisResult = AnalysisResultDTO.builder()
                                    .feedbackMood(FeedbackMood.NEGATIVE)
                                    .criticality(5)
                                    .suggestion("suggestion text")
                                    .build();

                            FeedbackEntity feedback = FeedbackEntity.builder()
                                    .user(user)
                                    .feedbackText(messageText)
                                    .feedbackMood(analysisResult.getFeedbackMood())
                                    .criticality(analysisResult.getCriticality())
                                    .suggestion(analysisResult.getSuggestion())
                                    .build();

                            if (feedback.getCriticality() >= 4) {
                                trelloService.createCard(feedback);
                            }
                            googleSheetsService.appendRow(feedback);
                            feedbackDao.save(feedback);

                            SendMessage message = new SendMessage();
                            message.setChatId(chatId);
                            message.setText("Thank you for your feedback! It has been recorded)");

                            try {
                                execute(message);
                            } catch (TelegramApiException e) {
                                e.printStackTrace();
                            }

                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        }
    }


    @Override
    public String getBotUsername() {
        return PropertiesReader.get("telegram.bot.username");
    }

    @Override
    public String getBotToken() {
        return PropertiesReader.get("telegram.bot.token");
    }
}