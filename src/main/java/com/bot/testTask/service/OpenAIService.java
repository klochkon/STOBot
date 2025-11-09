package com.bot.testTask.service;


import com.bot.testTask.DTO.AnalysisResultDTO;
import com.fasterxml.jackson .databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import kong.unirest.Unirest;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

@RequiredArgsConstructor
public class OpenAIService {


    private final String apiKey;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiUrl;
    private final String prompt;


    public AnalysisResultDTO analysisFeedback(String feedbackText) throws IOException {

        String.format(prompt, feedbackText);

        String requestBody = String.format("""
                {
                    "model": "gpt-4.1",
                    "input": "%s"
                }
                """, prompt);

        String response = Unirest.post(apiUrl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .body(requestBody)
                .asString()
                .getBody();

        String content = JsonPath.read(response, "$.output[0].content[0].text");

        return objectMapper.readValue(content, AnalysisResultDTO.class);
    }
}
