package ru.stavarachi.infrastructure.telegram.handler;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.stavarachi.application.service.RegistrationService;
import ru.stavarachi.application.util.MessageUtil;
import ru.stavarachi.domain.user.UserInfo;

public class StartCommandHandler {
    private final RegistrationService registrationService;
    private final MessageUtil messageUtil;

    public StartCommandHandler(RegistrationService registrationService, MessageUtil messageUtil) {
        this.registrationService = registrationService;
        this.messageUtil = messageUtil;
    }

    public void startCommand(TelegramLongPollingBot bot, @NotNull Update update, Long chatId) {
        var from = update.getMessage().getFrom();

        UserInfo userInfo;

        if (update.getMessage().getChat().isGroupChat() || update.getMessage().getChat().isSuperGroupChat()) {
            userInfo = createGroupUserInfo(chatId);
        } else if (update.getMessage().getChat().isUserChat()){
            userInfo = createPrivateUserInfo(chatId, from);
        } else {
            return;
        }

        registrationService.registerChat(chatId, userInfo);

        messageUtil.sendMessage(bot, chatId, "✅Бот запущен.");
        messageUtil.sendMessage(bot, chatId, "⚠️ВНИМАНИЕ! Перед использованием бота просим вас установить необходимую вам группу командой /setdefaultgroup.");
    }

    @NotNull
    @Contract("_ -> new")
    private UserInfo createGroupUserInfo(Long chatId) {
        return new UserInfo(
                chatId,
                "Группа",
                "Группа",
                "Группа",
                false
        );
    }

    @NotNull
    @Contract("_, _ -> new")
    private UserInfo createPrivateUserInfo(Long chatId, org.telegram.telegrambots.meta.api.objects.User from) {
        return new UserInfo(
                chatId,
                from.getUserName(),
                from.getFirstName(),
                from.getLastName(),
                false
        );
    }
}
