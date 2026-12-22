package benakka.ebankbot.controllers;

import benakka.ebankbot.agents.EbankAiAgent;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.QueryParam;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
public class EbankChatbotController {
    private EbankAiAgent ebankAiAgent;

    public EbankChatbotController(EbankAiAgent ebankAiAgent) {
        this.ebankAiAgent = ebankAiAgent;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(@RequestParam(name="query", defaultValue="Bonjour") String query, @RequestParam(name = "conversationId", defaultValue = "test") String conversationId) {
        return ebankAiAgent.chat(query, conversationId);
    }

    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam(name="query", defaultValue="Bonjour") String query, @RequestParam(name = "conversationId", defaultValue = "test") String conversationId){
        return ebankAiAgent.chatStream(query, conversationId);
    }

}