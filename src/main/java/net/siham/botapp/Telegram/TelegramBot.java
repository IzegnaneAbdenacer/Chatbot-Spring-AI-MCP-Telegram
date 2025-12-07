package net.siham.botapp.Telegram;

import jakarta.annotation.PostConstruct;
import net.siham.botapp.agents.AIAgent;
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

//TelegramBot est un component, qu'on va l'instancier au demarrage de l'app
@Component
public class TelegramBot extends TelegramLongPollingBot {
    @Value("${telegram.api.key}")
    private String telegrramBotToken;
    private AIAgent aiAgent;

    public TelegramBot (AIAgent aiAgent){
        this.aiAgent = aiAgent;
    }

    @PostConstruct
    public void registerTelegramBoot(){
        //au demarage l'agrent ai va faire subscribe a l'api de telegram
        try {
        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    //la methode s'execute quand un client telegram envoie un message, elle recoit les msgs
    @Override
    public void onUpdateReceived(Update telegramRequest){
        try {
            if(!telegramRequest.hasMessage())return;
            String messageText = telegramRequest.getMessage().getText();
            Long chatId = telegramRequest.getMessage().getChatId();
            sendTypingQuestion(chatId);
            String answer = aiAgent.askAgent(messageText);
            sendTextMessage(chatId, answer);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBotUsername(){
        return "SihamAiBot";
    }

    @Override
    public String getBotToken(){
        return telegrramBotToken;
    }

    private void sendTextMessage(long chatId, String text) throws TelegramApiException {
    SendMessage sendMessage= new SendMessage(String.valueOf(chatId), text);
    execute(sendMessage);
    }
    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction sendChatAction = new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }

}