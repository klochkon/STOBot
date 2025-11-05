package service;


import DTO.AnalysisResultDTO;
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


    public AnalysisResultDTO analysisFeedback(String feedbackText) throws IOException {

        String prompt = "Проаналізуй наступний відгук від співробітника: \"" + feedbackText + "\". " +
                "Поверни відповідь у форматі JSON з полями: " +
                "'feedbackMood' ('POSITIVE', 'NEGATIVE', 'NEUTRAL'), " +
                "'criticality' (число від 1 до 5), " +
                "'suggestion' (коротка пропозиція, як вирішити проблему).";

        String requestBody = String.format("""
                {
                    "model": "gpt-4.1",
                    "input": "%s"
                }
                """, prompt.replace("\"", "\\\""));

        System.out.println("1");
        String response = Unirest.post(apiUrl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .body(requestBody)
                .asString()
                .getBody();

        System.out.println("2");
        System.out.println(response);
        String content = JsonPath.read(response, "$.output[0].content[0].text");

        System.out.println("3");
        return objectMapper.readValue(content, AnalysisResultDTO.class);
    }
}
