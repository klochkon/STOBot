package com.bot.testTask.entity;

import com.bot.testTask.Enums.FeedbackMood;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Entity
@Table(name = "feedbacks")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedbackEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_chat_id")
    private TelegramUser user;

    @Column(name = "feedback_text")
    private String feedbackText;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_mood")
    private FeedbackMood feedbackMood;

    @Column(name = "criticality")
    private int criticality;

    @Column(name = "suggestion")
    private String suggestion;
}