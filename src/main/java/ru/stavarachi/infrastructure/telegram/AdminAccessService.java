package ru.stavarachi.infrastructure.telegram;

import org.jetbrains.annotations.NotNull;
import ru.stavarachi.config.AppConfig;

public class AdminAccessService {
    private final AppConfig appConfig;

    public AdminAccessService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public boolean isAdmin(@NotNull Long chatId) {
        return chatId.equals(appConfig.getAdminId());
    }
}
