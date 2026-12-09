package ma.enset.ebank.bot;
import java.util.*; import java.time.Instant; import java.math.BigDecimal; import com.fasterxml.jackson.databind.JsonNode; import org.springframework.stereotype.Component;
@Component public class TelegramCreditFlow {
 private final CreditMcpClient mcp;private final EbankAiAgent agent;private final Map<Long,Draft> drafts=new HashMap<>();
 private static class Draft { BigDecimal amount;Integer duration;String id=UUID.randomUUID().toString();Instant expires=Instant.now().plusSeconds(600); }
 public TelegramCreditFlow(CreditMcpClient m,EbankAiAgent a){mcp=m;agent=a;}
 public synchronized String handle(long id,String input){String t=input.trim();drafts.entrySet().removeIf(e->e.getValue().expires.isBefore(Instant.now()));
 if(t.equalsIgnoreCase("/start"))return "E-Bank : /lier CODE (code Angular), /credit (déposer), /suivi (mes demandes), /annuler. Ne partagez pas votre code.";
 if(t.equalsIgnoreCase("/annuler")){drafts.remove(id);return "Échange annulé. Aucun nouveau dépôt sans confirmation.";}
 if(t.startsWith("/lier ")){drafts.remove(id);try{mcp.call("linkTelegram",Map.of("telegramId",id,"code",t.substring(6).trim()));return "Compte Telegram associé.";}catch(Exception e){return "Association impossible : vérifiez le code Angular (valide 5 minutes).";}}
 if(t.equalsIgnoreCase("/suivi")){try{JsonNode result=mcp.call("myCredits",Map.of("telegramId",id));return "Mes demandes :\n"+result.toPrettyString();}catch(Exception e){return "Suivi indisponible. Associez d’abord votre compte Angular.";}}
 if(t.equalsIgnoreCase("/credit")){if(drafts.containsKey(id))return "Une demande est en cours. Continuez ou /annuler.";try{mcp.call("myCredits",Map.of("telegramId",id));}catch(Exception e){return "Associez d’abord votre compte : /lier CODE (ou service indisponible).";}drafts.put(id,new Draft());return "Montant souhaité en MAD ?";}
 Draft d=drafts.get(id);if(d==null){if(t.equalsIgnoreCase("CONFIRMER"))return "Aucune demande en cours. Utilisez /credit.";return agent.chat(t);}
 if(d.amount==null){try{var a=new BigDecimal(t.replace(',','.'));if(a.signum()<=0||a.stripTrailingZeros().scale()>2||a.compareTo(new BigDecimal("999999999999.99"))>0)throw new NumberFormatException();d.amount=a;return "Durée en mois (1 à 600) ?";}catch(Exception e){return "Montant positif, au maximum 2 décimales.";}}
 if(d.duration==null){try{int n=Integer.parseInt(t);if(n<1||n>600)throw new NumberFormatException();d.duration=n;return "Récapitulatif : "+d.amount+" MAD, "+n+" mois. Tapez CONFIRMER pour déposer, ou /annuler.";}catch(Exception e){return "Durée entière entre 1 et 600 mois.";}}
 if(!t.equalsIgnoreCase("CONFIRMER"))return "Tapez exactement CONFIRMER ou /annuler.";
 try{var result=mcp.call("submitCredit",Map.of("telegramId",id,"amount",d.amount,"duration",d.duration,"submissionId",d.id));drafts.remove(id);return "Demande enregistrée : "+(result.has("reference")?result.get("reference").asText():result.toPrettyString());}catch(Exception e){return "Dépôt non confirmé par le serveur. Réessayez CONFIRMER avec la même demande ou consultez /suivi.";}
 }
}