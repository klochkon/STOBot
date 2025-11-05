package DTO;

import Enums.FeedbackMood;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AnalysisResultDTO {
    private FeedbackMood feedbackMood;
    private int criticality;
    private String suggestion;
}