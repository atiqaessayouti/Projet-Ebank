package ma.enset.ebank.bot;

import jakarta.annotation.PostConstruct;
 import jakarta.annotation.PreDestroy;
 import java.util.concurrent.*;
 import net.dv8tion.jda.api.JDA;
 import net.dv8tion.jda.api.JDABuilder;
 import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
 import net.dv8tion.jda.api.hooks.ListenerAdapter;
 import net.dv8tion.jda.api.requests.GatewayIntent;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
 import org.springframework.stereotype.Component;
 @Component @ConditionalOnProperty(name="discord.enabled",havingValue="true")
 public class DiscordClient extends ListenerAdapter {
     private final String token; private final EbankAiAgent agent; private JDA jda;
     private final ExecutorService executor=Executors.newSingleThreadExecutor();
     public DiscordClient(@Value("${discord.token}") String token,EbankAiAgent agent){this.token=token;this.agent=agent;}
     @PostConstruct public void start(){
         if(token.isBlank()) throw new IllegalArgumentException("DISCORD_BOT_TOKEN manquant");
         jda=JDABuilder.createDefault(token).enableIntents(GatewayIntent.MESSAGE_CONTENT,GatewayIntent.DIRECT_MESSAGES).addEventListeners(this).build();
     }
     @Override public void onMessageReceived(MessageReceivedEvent event){
         if(event.getAuthor().isBot() || event.isWebhookMessage())return;
         String query=event.getMessage().getContentRaw();
         if(event.isFromGuild()){
             if(!query.startsWith("!chat ")) return;
             query=query.substring(6).trim();
         }
         if(query.isBlank())return;
         String prompt=query;
         executor.submit(()->{
             String response;
             try{response=agent.chat(prompt);}catch(Exception e){response="Assistant temporairement indisponible.";}
             for(int pos=0;pos<response.length();){int end=Math.min(pos+1900,response.length());if(end<response.length() && Character.isHighSurrogate(response.charAt(end-1)))end--;event.getChannel().sendMessage(response.substring(pos,end)).setAllowedMentions(java.util.Collections.emptyList()).queue();pos=end;}
         });
     }
     @PreDestroy public void stop(){executor.shutdownNow();if(jda!=null)jda.shutdown();}
 }