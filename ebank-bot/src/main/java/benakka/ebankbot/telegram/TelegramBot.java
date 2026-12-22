package benakka.ebankbot.telegram;

import benakka.ebankbot.agents.EbankAiAgent;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger LOGGER =
            Logger.getLogger(TelegramBot.class.getName());

    private final EbankAiAgent aiAgent;
    private final CreditMcpInvoker creditMcpInvoker;
    private final ConcurrentHashMap<Long, CreditDraft> drafts =
            new ConcurrentHashMap<>();
    private final TelegramLinkClient telegramLinkClient;

    public TelegramBot(
            @Value("${telegram.token}") String telegramBotToken,
            EbankAiAgent aiAgent,
            CreditMcpInvoker creditMcpInvoker, TelegramLinkClient telegramLinkClient
    ) {
        super(telegramBotToken);
        this.aiAgent = aiAgent;
        this.creditMcpInvoker = creditMcpInvoker;
        this.telegramLinkClient = telegramLinkClient;
    }

    @Override
    public String getBotUsername() {
        return "bf_ebank_test_bot";
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            new TelegramBotsApi(DefaultBotSession.class).registerBot(this);
        } catch (TelegramApiException e) {
            throw new IllegalStateException("Could not register Telegram bot", e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        var message = update.getMessage();
        Long chatId = message.getChatId();
        Long telegramUserId = message.getFrom().getId();
        String text = message.getText().trim();

        try {
            if (!"private".equals(message.getChat().getType())) {
                sendText(chatId, "Utilise le bot en conversation privée.");
                return;
            }

            if (text.equalsIgnoreCase("/link") || text.startsWith("/link ")) {
                String[] parts = text.split("\\s+", 2);

                if (parts.length != 2 || parts[1].isBlank()) {
                    sendText(chatId, "Utilise la commande : /link CODE");
                    return;
                }

                telegramLinkClient.link(parts[1].trim(), telegramUserId);
                sendText(chatId, "Compte Telegram associé avec succès.");
                return;
            }

            if ("/credit".equalsIgnoreCase(text)) {
                if (!telegramLinkClient.isLinked(telegramUserId)) {
                    sendText(chatId, "Associe d'abord ton compte avec /link CODE.");
                    return;
                }

                drafts.put(telegramUserId, new CreditDraft(null, null, Step.AMOUNT));
                sendText(chatId, "Quel montant souhaitez-vous emprunter ?");
                return;
            }

            if ("/mes-demandes".equalsIgnoreCase(text)) {
                if (!telegramLinkClient.isLinked(telegramUserId)) {
                    sendText(chatId, "Associe d'abord ton compte avec /link CODE.");
                    return;
                }

                sendText(
                        chatId,
                        creditMcpInvoker.getMyCreditRequests(telegramUserId)
                );
                return;
            }

            if ("/annuler".equalsIgnoreCase(text)) {
                drafts.remove(telegramUserId);
                sendText(chatId, "Demande annulée.");
                return;
            }

            CreditDraft draft = drafts.get(telegramUserId);
            if (draft != null) {
                handleCreditDraft(chatId, telegramUserId, text, draft);
                return;
            }

            sendTyping(chatId);
            sendText(chatId, aiAgent.chat(text, telegramUserId.toString()));

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Telegram update failed", e);
            try {
                sendText(chatId, "Une erreur est survenue. Réessaie plus tard.");
            } catch (TelegramApiException sendError) {
                LOGGER.log(Level.SEVERE, "Could not send Telegram error message", sendError);
            }
        }
    }

    private void handleCreditDraft(
            Long chatId,
            Long telegramUserId,
            String text,
            CreditDraft draft
    ) throws TelegramApiException {
        switch (draft.step()) {
            case AMOUNT -> {
                BigDecimal amount;
                try {
                    amount = new BigDecimal(text.replace(',', '.'));
                } catch (NumberFormatException e) {
                    sendText(chatId, "Montant invalide. Saisis un montant numérique.");
                    return;
                }

                if (amount.signum() <= 0) {
                    sendText(chatId, "Le montant doit être supérieur à zéro.");
                    return;
                }

                drafts.put(telegramUserId, new CreditDraft(amount, null, Step.DURATION));
                sendText(chatId, "Quelle durée souhaitez-vous, en mois ?");
            }
            case DURATION -> {
                int duration;
                try {
                    duration = Integer.parseInt(text);
                } catch (NumberFormatException e) {
                    sendText(chatId, "Durée invalide. Saisis un nombre de mois.");
                    return;
                }

                if (duration <= 0) {
                    sendText(chatId, "La durée doit être supérieure à zéro.");
                    return;
                }

                CreditDraft confirmedDraft =
                        new CreditDraft(draft.amount(), duration, Step.CONFIRMATION);
                drafts.put(telegramUserId, confirmedDraft);

                sendText(
                        chatId,
                        "Récapitulatif :\nMontant : " + draft.amount()
                                + "\nDurée : " + duration + " mois\n"
                                + "Réponds CONFIRMER pour déposer la demande, "
                                + "ou ANNULER pour l'abandonner."
                );
            }
            case CONFIRMATION -> {
                if ("ANNULER".equalsIgnoreCase(text)) {
                    drafts.remove(telegramUserId, draft);
                    sendText(chatId, "Demande annulée.");
                    return;
                }

                if (!"CONFIRMER".equalsIgnoreCase(text)) {
                    sendText(chatId, "Réponds CONFIRMER ou ANNULER.");
                    return;
                }

                if (!drafts.remove(telegramUserId, draft)) {
                    sendText(chatId, "Cette demande a déjà été traitée.");
                    return;
                }

                String reference = creditMcpInvoker.submit(
                        telegramUserId,
                        draft.amount(),
                        draft.duration()
                );

                sendText(chatId, "Demande enregistrée. Référence : " + reference);
            }
        }
    }

    private void sendTyping(Long chatId) throws TelegramApiException {
        SendChatAction action = new SendChatAction();
        action.setChatId(chatId.toString());
        action.setAction(ActionType.TYPING);
        execute(action);
    }

    private void sendText(Long chatId, String text) throws TelegramApiException {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        execute(message);
    }

    private enum Step {
        AMOUNT,
        DURATION,
        CONFIRMATION
    }

    private record CreditDraft(
            BigDecimal amount,
            Integer duration,
            Step step
    ) {
    }
}