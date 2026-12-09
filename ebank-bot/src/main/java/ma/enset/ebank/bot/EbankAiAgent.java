package ma.enset.ebank.bot;

import org.springframework.ai.chat.client.ChatClient;
 import org.springframework.ai.tool.ToolCallbackProvider;
 import org.springframework.stereotype.Service;
 @Service
 public class EbankAiAgent {
     private final ChatClient chatClient;
     public EbankAiAgent(ChatClient.Builder builder,ToolCallbackProvider tools){
         chatClient=builder.defaultSystem("Tu es un assistant bancaire pédagogique. Toutes les données sont fictives. Utilise les outils MCP pour les données et ne les invente pas. N'effectue une création de client ou de compte que si la demande explicite contient tous les paramètres. Indique les indisponibilités. Réponds en français, sauf demande contraire.").defaultToolCallbacks(tools).build();
     }
     public String chat(String query){
         if(query==null || query.isBlank()) return "Veuillez saisir une question.";
         String answer=chatClient.prompt().user(query).call().content();
         return answer==null?"Aucune réponse du modèle.":answer;
     }
 }