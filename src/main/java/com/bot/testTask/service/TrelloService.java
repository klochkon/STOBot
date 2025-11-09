package com.bot.testTask.service;

import com.bot.testTask.entity.FeedbackEntity;
import kong.unirest.Unirest;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
public class TrelloService {
    private final String apiKey;
    private final String apiToken;
    private final String listId;
    private final String apiUrl;

    public void createCard(FeedbackEntity feedback) {
        String cardName = String.format("Критичний відгук (%d/5) від %s",
                feedback.getCriticality(),
                feedback.getUser().getRole());

        String cardDescription = String.format(
                """
                **Відгук від:** %s (%s)
                
                **Текст:**
                %s
                
                **Пропозиція від AI:**
                %s
                """,
                feedback.getUser().getRole(),
                feedback.getUser().getBranch(),
                feedback.getFeedbackText(),
                feedback.getSuggestion());

        Unirest.post(apiUrl)
                .header("Accept", "application/json")
                .queryString("idList", listId)
                .queryString("key", apiKey)
                .queryString("token", apiToken)
                .queryString("name", cardName)
                .queryString("desc", cardDescription)
                .asJson();
    }
}
