package ru.stavarachi.infrastructure.telegram.handler;

import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import ru.stavarachi.application.service.report.UserReportService;
import ru.stavarachi.application.service.report.UserStatsService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.config.StorageConfig;
import ru.stavarachi.domain.user.UserSettings;
import ru.stavarachi.infrastructure.telegram.AdminAccessService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class AdminCommandHandler {
    private final UserReportService userReportService;
    private final UserStatsService userStatsService;
    private final AdminAccessService adminAccessService;
    private final MessageUtil messageUtil;

    public AdminCommandHandler(UserReportService userReportService, UserStatsService userStatsService, AdminAccessService adminAccessService, MessageUtil messageUtil) {
        this.userReportService = userReportService;
        this.userStatsService = userStatsService;
        this.adminAccessService = adminAccessService;
        this.messageUtil = messageUtil;
    }

    public void sendMessage(TelegramLongPollingBot bot, @NotNull Long chatId, List<UserSettings> userSettings, String text) {
        if (adminAccessService.isAdmin(chatId)) {
            for (UserSettings settings : userSettings) {
                if (settings.isNotification()) {
                    messageUtil.sendMessage(bot, settings.getChatId(), text);
                }
            }
        } else {
            messageUtil.sendMessage(bot, chatId, "❌У вас недостаточно прав!");
        }
    }

    public void logCommand(TelegramLongPollingBot bot, @NotNull Long chatId) {
        if (adminAccessService.isAdmin(chatId)) {
            messageUtil.sendDocument(bot, chatId, "🗒️Отсчет о работе бота:", StorageConfig.logger());
        } else {
            messageUtil.sendMessage(bot, chatId, "❌У вас недостаточно прав!");
        }
    }

    public void usersCommand(TelegramLongPollingBot bot, @NotNull Long chatId) {
        if (adminAccessService.isAdmin(chatId)) {
            try {
                Path report = userReportService.generateUsersReport();
                messageUtil.sendDocument(bot, chatId, "📃 Отчёт о пользователях\n👥Используемые группы\n" + userStatsService.generateStats(), report);

                Files.deleteIfExists(report);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            messageUtil.sendMessage(bot, chatId, "❌У вас недостаточно прав!");
        }
    }
}
