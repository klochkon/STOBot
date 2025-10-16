package entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "feedbacks")
@Data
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
    private FeedbackMood FeedbackMood;

    @Column(name = "criticality")
    private int criticality;

    @Column(name = "suggestion")
    private String suggestion;
}