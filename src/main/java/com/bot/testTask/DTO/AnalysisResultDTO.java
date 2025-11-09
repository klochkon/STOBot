package com.bot.testTask.DTO;

import com.bot.testTask.Enums.FeedbackMood;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AnalysisResultDTO {
    private FeedbackMood feedbackMood;
    private int criticality;
    private String suggestion;
}