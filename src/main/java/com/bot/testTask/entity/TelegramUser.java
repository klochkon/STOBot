package com.bot.testTask.entity;

import com.bot.testTask.Enums.ConversationState;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table(name = "telegram_user")
@Entity
@NoArgsConstructor
@Data
public class TelegramUser {

    @Id
    private Long chatId;

    @Column(name = "user_role")
    private String role;

    @Column(name = "branch")
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "conversation_state")
    private ConversationState conversationState;

}
