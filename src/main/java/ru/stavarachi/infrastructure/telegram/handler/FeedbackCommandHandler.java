package ru.stavarachi.infrastructure.telegram.handler;

import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import ru.stavarachi.application.service.FeedbackService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.config.AppConfig;
import ru.stavarachi.domain.feedback.Feedback;
import ru.stavarachi.domain.feedback.RequestStatus;
import ru.stavarachi.infrastructure.telegram.AdminAccessService;
import ru.stavarachi.infrastructure.telegram.keyboards.FeedbackKeyboardService;

import java.util.List;

@Slf4j
public class FeedbackCommandHandler {
    private final FeedbackService feedbackService;
    private final AdminAccessService adminAccessService;
    private final FeedbackKeyboardService feedbackKeyboardService;
    private final MessageUtil messageUtil;
    private final AppConfig appConfig;

    public FeedbackCommandHandler(FeedbackService feedbackService, AdminAccessService adminAccessService, FeedbackKeyboardService feedbackKeyboardService, MessageUtil messageUtil, AppConfig appConfig) {
        this.feedbackService = feedbackService;
        this.adminAccessService = adminAccessService;
        this.feedbackKeyboardService = feedbackKeyboardService;
        this.messageUtil = messageUtil;
        this.appConfig = appConfig;
    }

    public void sendFeedback(TelegramLongPollingBot bot, Long chatId, String text) {
        if (chatId < 0) {
            messageUtil.sendMessage(bot, chatId, "⚠️Отправлять ошибки можно только в личном чате с ботом - @khtcbot");
            return;
        }

        if (text.isBlank()) {
            messageUtil.sendMessage(bot, chatId, "⚠️Корректная форма заполнения - /feedback <Сообщение об ошибке>");
            return;
        }

        Feedback feedback = new Feedback(chatId, text);
        feedbackService.save(feedback);


        messageUtil.sendMessage(bot, appConfig.getAdminGroupId(), text);
        messageUtil.sendKeyboard(bot, appConfig.getAdminGroupId(), "Новая заявка от: " + feedback.getChatId() + "\nАйди заявки: " + feedback.getId(), feedbackKeyboardService.build());
        log.info("Feedback message saved: {}", text);
    }

    public void feedbackArchive(TelegramLongPollingBot bot, @NotNull Long chatId) {
        if (adminAccessService.isAdmin(chatId)) {
            List<Feedback> feedbackList = feedbackService.getAll()
                    .stream()
                    .filter(feedback -> feedback.getRequestStatus().equals(RequestStatus.REJECTED))
                    .toList();

            StringBuilder text = new StringBuilder();

            for (Feedback feedback : feedbackList) {
                String message = "❌" + "Сообщение: " + feedback.getMessage() + "\n\n";
                text.append(message);
            }

            messageUtil.sendMessage(bot, chatId, String.valueOf(text));
        } else {
            messageUtil.sendMessage(bot, chatId, "❌У вас недостаточно прав!");
        }
    }

    public void feedbackActive(TelegramLongPollingBot bot, @NotNull Long chatId) {
        if (adminAccessService.isAdmin(chatId)) {
            List<Feedback> feedbackList = feedbackService.getAll()
                    .stream()
                    .filter(
                            feedback -> feedback.getRequestStatus().equals(RequestStatus.APPROVED) ||
                                    feedback.getRequestStatus().equals(RequestStatus.PENDING)
                    )
                    .toList();

            StringBuilder text = new StringBuilder();

            for (Feedback feedback : feedbackList) {
                String emoji = feedback.getRequestStatus() == RequestStatus.APPROVED ? "✅" : "🕐";
                String message = emoji + "Сообщение: " + feedback.getMessage() + "\n\n";
                text.append(message);
            }

            messageUtil.sendMessage(bot, chatId, String.valueOf(text));
        } else {
            messageUtil.sendMessage(bot, chatId, "❌У вас недостаточно прав!");
        }
    }
}
