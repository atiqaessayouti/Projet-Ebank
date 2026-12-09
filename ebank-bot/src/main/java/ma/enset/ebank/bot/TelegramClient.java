package ma.enset.ebank.bot;

import java.util.Map;
 import com.fasterxml.jackson.databind.JsonNode;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
 import org.springframework.stereotype.Component;
 import org.springframework.scheduling.annotation.Scheduled;
 import org.springframework.web.client.RestClient;
 import org.springframework.http.client.SimpleClientHttpRequestFactory;
 import org.slf4j.Logger; import org.slf4j.LoggerFactory;
 @Component @ConditionalOnProperty(name="telegram.enabled",havingValue="true")
 public class TelegramClient {
     private static final Logger log=LoggerFactory.getLogger(TelegramClient.class);
     private final RestClient client; private final TelegramCreditFlow flow; private long offset=0;
     public TelegramClient(@Value("${telegram.token}") String token,TelegramCreditFlow flow){
         if(token.isBlank()) throw new IllegalArgumentException("TELEGRAM_BOT_TOKEN manquant");
         this.flow=flow;
         var factory=new SimpleClientHttpRequestFactory(); factory.setConnectTimeout(5000);factory.setReadTimeout(20000);
         client=RestClient.builder().requestFactory(factory).baseUrl("https://api.telegram.org/bot"+token).build();
     }
     @Scheduled(fixedDelay=1000) public void poll(){
         try{
             JsonNode updates=client.get().uri("/getUpdates?offset={offset}&timeout=10",offset).retrieve().body(JsonNode.class);
             if(updates==null) return;
             for(JsonNode update:updates.path("result")){
                 offset=update.path("update_id").asLong()+1;
                 JsonNode msg=update.path("message");
                 if(!msg.hasNonNull("text") || !"private".equals(msg.path("chat").path("type").asText())) continue;
                 long id=msg.path("chat").path("id").asLong();
                 if(id<=0 || msg.path("from").path("id").asLong()!=id) continue;
                 String text=msg.path("text").asText();
                 String response;
                 try{response=flow.handle(id,text);}catch(Exception e){response="Assistant temporairement indisponible.";}
                 for(int pos=0;pos<response.length();){int end=Math.min(pos+3500,response.length());if(end<response.length() && Character.isHighSurrogate(response.charAt(end-1)))end--;client.post().uri("/sendMessage").body(Map.of("chat_id",id,"text",response.substring(pos,end))).retrieve().toBodilessEntity();pos=end;}
             }
         }catch(Exception e){log.warn("Telegram: requête échouée ({})",e.getClass().getSimpleName());}
     }
 }