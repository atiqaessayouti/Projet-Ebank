package ma.enset.ebank.bot;

import org.springframework.web.bind.annotation.*;
 import org.springframework.http.MediaType;
 @RestController
 public class ChatController {
     private final EbankAiAgent agent;
     public ChatController(EbankAiAgent agent){this.agent=agent;}
     @GetMapping(value="/chat",produces=MediaType.TEXT_PLAIN_VALUE) public String chat(@RequestParam String query){return agent.chat(query);}
 }