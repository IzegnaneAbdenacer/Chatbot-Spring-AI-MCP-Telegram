package net.siham.botapp.web;

import net.siham.botapp.agents.AIAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;


@RestController
public class ChatController {
    //avec chat client on peut communiquer avec LLMs
    private AIAgent aiAgent;
    //injection de dependdances via le constructeur
    public ChatController (AIAgent aiAgent){
        this.aiAgent = aiAgent;
    }

    @GetMapping("/chat")
   public String chat(String query){
    return aiAgent.askAgent(query);
   }
}
