package ru.stavarachi.handler;

import org.jetbrains.annotations.NotNull;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.stavarachi.application.service.UserSettingService;
import ru.stavarachi.config.*;
import ru.stavarachi.domain.user.UserSettings;
import ru.stavarachi.factory.components.CommandHandlerComponent;
import ru.stavarachi.infrastructure.telegram.BotCommandService;
import ru.stavarachi.port.Handler;

import java.util.Optional;

public class CommandHandler implements Handler<Void> {
    private final BotCommandService botCommandService;
    private final UserSettingService userSettingService;
    private final CommandHandlerComponent commandHandlerComponent;

    public CommandHandler(BotCommandService botCommandService, UserSettingService userSettingService, CommandHandlerComponent commandHandlerComponent) {
        this.botCommandService = botCommandService;
        this.userSettingService = userSettingService;
        this.commandHandlerComponent = commandHandlerComponent;
    }

    private final String callsPath = PathConfig.getCallsPath();

    public Void handle(@NotNull Update update, TelegramLongPollingBot bot) throws Exception {
        botCommandService.register(bot);
        if (!update.hasMessage() || !update.getMessage().hasText()) return null;

        String command = update.getMessage().getText();
        long chatId = update.getMessage().getChatId();

        Optional<UserSettings> optionalUserSettings = userSettingService.getSetting(chatId);

        if (optionalUserSettings.isEmpty()) {
            commandHandlerComponent.startCommandHandler().startCommand(bot, update, chatId);
            return null;
        }

        UserSettings userSettings = optionalUserSettings.get();

        String[] commandSplit = command.split(" ", 2);
        String cmd = commandSplit[0];

        if (cmd.contains("@")) {
            cmd = cmd.substring(0, cmd.indexOf("@"));
        }

        switch (cmd) {
            case "/start" -> commandHandlerComponent.startCommandHandler().startCommand(bot, update, chatId);
            case "/rasp" -> commandHandlerComponent.scheduleCommandHandler().raspCommand(bot, chatId, userSettings);
            case "/nextrasp" -> commandHandlerComponent.scheduleCommandHandler().setDayForRaspCommand(bot, chatId);
            case "/setdefaultgroup" -> commandHandlerComponent.groupCommandHandler().setDefaultGroupCommand(bot, chatId);
            case "/settings" -> commandHandlerComponent.settingsCommandHandler().settings(bot, chatId);
            case "/feedback" -> commandHandlerComponent.feedbackCommandHandler().sendFeedback(bot, chatId, commandSplit[1]);
            case "/zvonki" -> commandHandlerComponent.scheduleCommandHandler().zvonkiCommand(bot, chatId, callsPath);
            case "/info" -> commandHandlerComponent.infoCommandHandler().infoCommand(bot, chatId);
            case "/log" -> commandHandlerComponent.adminCommandHandler().logCommand(bot, chatId);
            case "/users" -> commandHandlerComponent.adminCommandHandler().usersCommand(bot, chatId);
            case "/send" -> commandHandlerComponent.adminCommandHandler().sendMessage(bot, chatId, userSettingService.getAll(), commandSplit[1]);
            case "/fb" -> commandHandlerComponent.feedbackCommandHandler().feedbackActive(bot, chatId);
            case "/fba" -> commandHandlerComponent.feedbackCommandHandler().feedbackArchive(bot, chatId);
            default -> {}
        }
        return null;
    }
}
