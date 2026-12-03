package commandJob.telegram;

import commandJob.dto.RecommendationDto;
import commandJob.recommendation.RecommendationService;
import commandJob.user.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RecommendationBot extends TelegramLongPollingBot {

    private final String username;
    private final RecommendationService recommendationService;
    private final UserService userService;

    public RecommendationBot(@Value("${telegram.bot.username}") String username,
                             @Value("${telegram.bot.token}") String token,
                             RecommendationService recommendationService,
                             UserService userService) {
        super(token);
        this.username = username;
        this.recommendationService = recommendationService;
        this.userService = userService;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;
        String text = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();

        if (text.equals("/start")) {
            send(chatId, """
                Привет! Я бот рекомендаций.
                Команда: /recommend <username>
                """);
        } else if (text.startsWith("/recommend")) {
            String[] parts = text.split("\\s+", 2);
            if (parts.length < 2) {
                send(chatId, "Укажите username: /recommend username");
                return;
            }
            String uname = parts[1].trim();
            Optional<UUID> userId = userService.findUniqueIdByUsername(uname);
            if (userId.isEmpty()) {
                send(chatId, "Пользователь не найден");
                return;
            }
            List<RecommendationDto> recs = recommendationService.getRecommendations(userId.get());
            if (recs.isEmpty()) {
                send(chatId, "Пользователь не найден");  // или «нет рекомендаций» — уточните
                return;
            }
            String name = userService.getFullName(userId.get());
            StringBuilder sb = new StringBuilder("Здравствуйте, ").append(name).append("!\n");
            sb.append("Новые продукты для вас:\n");
            for (RecommendationDto r : recs) {
                sb.append("- ").append(r.getName()).append(": ").append(r.getText()).append("\n");
            }
            send(chatId, sb.toString());
        } else {
            send(chatId, "Неизвестная команда. Попробуйте /start");
        }
    }

    private void send(Long chatId, String text) {
        try {
            execute(new SendMessage(chatId.toString(), text));
        } catch (TelegramApiException e) {
            // log
        }
    }
}