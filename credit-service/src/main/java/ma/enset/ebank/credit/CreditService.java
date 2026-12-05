package ma.enset.ebank.credit;
import java.util.*; import java.math.*; import java.time.*; import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import com.fasterxml.jackson.databind.ObjectMapper; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Service public class CreditService {
 private final CreditRepository credits; private final TelegramLinkRepository links; private final OutboxRepository outbox; private final ObjectMapper json;
 public CreditService(CreditRepository c,TelegramLinkRepository l,OutboxRepository o,ObjectMapper j){credits=c;links=l;outbox=o;json=j;}
 private static ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
 public record Deposit(BigDecimal amount,Integer duration){} public record Decision(String status,String reason){} public record Dashboard(long pending,long accepted,long refused,double averageHours){}
 public record View(String reference,String clientId,BigDecimal amount,int duration,String channel,String status,Instant createdAt,Instant decidedAt,String reason) {static View of(Credit c){return new View(c.reference,c.clientId,c.amount,c.duration,c.channel,c.status,c.createdAt,c.decidedAt,c.reason);}}
 @Transactional public View createAngular(String client,Deposit d){return create(client,d,"ANGULAR",UUID.randomUUID().toString());}
 @Transactional public View createTelegram(long telegramId,BigDecimal amount,int duration,String submissionId){
   var link=links.lockByTelegramId(telegramId).orElseThrow(()->error(HttpStatus.FORBIDDEN,"Compte Telegram non associé"));
   if(amount==null || submissionId==null || submissionId.length()>100 || submissionId.isBlank())throw error(HttpStatus.BAD_REQUEST,"Confirmation invalide");
   var previous=credits.findBySubmissionId(submissionId); if(previous.isPresent()){var c=previous.get();if(!c.clientId.equals(link.clientId)||!c.channel.equals("TELEGRAM")||c.amount.compareTo(amount)!=0||c.duration!=duration)throw error(HttpStatus.CONFLICT,"Confirmation déjà utilisée");return View.of(c);}
   return create(link.clientId,new Deposit(amount,duration),"TELEGRAM",submissionId);
 }
 private View create(String client,Deposit d,String channel,String submissionId){
   if(d==null||d.amount()==null||d.amount().signum()<=0||d.amount().compareTo(new BigDecimal("999999999999.99"))>0||d.amount().stripTrailingZeros().scale()>2||d.duration()==null||d.duration()<1||d.duration()>600)throw error(HttpStatus.BAD_REQUEST,"Montant positif (2 décimales), durée de 1 à 600 mois");
   Credit c=new Credit();c.reference="CR-"+UUID.randomUUID();c.clientId=client;c.amount=d.amount();c.duration=d.duration();c.channel=channel;c.status="EN_ATTENTE";c.createdAt=Instant.now();c.submissionId=submissionId;credits.save(c);event(c,"credit.created","CREATED");return View.of(c);
 }
 @Transactional public View decide(String ref,String advisor,Decision d){
   Credit c=credits.lockByReference(ref).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Demande inconnue"));
   if(!c.status.equals("EN_ATTENTE"))throw error(HttpStatus.CONFLICT,"Décision définitive");
   if(d==null||!("ACCEPTEE".equals(d.status())||"REFUSEE".equals(d.status()))||d.reason()==null||d.reason().isBlank()||d.reason().length()>1000)throw error(HttpStatus.BAD_REQUEST,"Décision et motif obligatoires");
   c.status=d.status();c.reason=d.reason().trim();c.advisorId=advisor;c.decidedAt=Instant.now();credits.save(c);event(c,"credit.decided","DECIDED");return View.of(c);
 }
 private void event(Credit c,String topic,String type){try{OutboxEvent e=new OutboxEvent();e.eventId=UUID.randomUUID().toString();e.reference=c.reference;e.topic=topic;e.createdAt=Instant.now();var payload=new LinkedHashMap<String,Object>();payload.put("eventId",e.eventId);payload.put("type",type);payload.put("reference",c.reference);payload.put("clientId",c.clientId);payload.put("channel",c.channel);payload.put("status",c.status);payload.put("amount",c.amount);payload.put("duration",c.duration);payload.put("createdAt",c.createdAt);payload.put("decidedAt",c.decidedAt);payload.put("reason",c.reason);e.payload=json.writeValueAsString(payload);outbox.save(e);}catch(Exception e){throw new IllegalStateException("Événement non enregistré",e);}}
 public List<View> mine(String client){return credits.findByClientIdOrderByCreatedAtDesc(client).stream().map(View::of).toList();}
 public View one(String client,String ref){return credits.findByReferenceAndClientId(ref,client).map(View::of).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Demande inaccessible"));}
 public List<View> all(Instant from,Instant to){if(from!=null&&to!=null&&!from.isBefore(to))throw error(HttpStatus.BAD_REQUEST,"Période invalide");return credits.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(from==null?Instant.parse("1970-01-01T00:00:00Z"):from,to==null?Instant.parse("9999-01-01T00:00:00Z"):to).stream().map(View::of).toList();}
 public Dashboard dashboard(Instant from,Instant to){var a=all(from,to);return new Dashboard(a.stream().filter(x->x.status().equals("EN_ATTENTE")).count(),a.stream().filter(x->x.status().equals("ACCEPTEE")).count(),a.stream().filter(x->x.status().equals("REFUSEE")).count(),a.stream().filter(x->x.decidedAt()!=null).mapToDouble(x->Duration.between(x.createdAt(),x.decidedAt()).toMillis()/3600000.0).average().orElse(0));}
 private String hash(String s){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 @Transactional public String issueCode(String client){var l=links.findById(client).orElse(new TelegramLink(client));if(l.telegramId!=null)throw error(HttpStatus.CONFLICT,"Compte déjà associé");String code=UUID.randomUUID().toString();l.codeHash=hash(code);l.expiresAt=Instant.now().plusSeconds(300);links.save(l);return code;}
 @Transactional public String bind(long telegramId,String code){if(telegramId<=0||code==null||code.length()!=36)throw error(HttpStatus.BAD_REQUEST,"Code invalide");var l=links.lockByCode(hash(code)).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"Code invalide"));if(l.expiresAt==null||l.expiresAt.isBefore(Instant.now())||l.telegramId!=null||links.findByTelegramId(telegramId).isPresent())throw error(HttpStatus.CONFLICT,"Code expiré ou compte déjà associé");l.telegramId=telegramId;l.codeHash=null;l.expiresAt=null;links.save(l);return "Compte Telegram associé.";}
 public boolean linked(String client){return links.findById(client).map(l->l.telegramId!=null).orElse(false);}
 public List<View> telegramMine(long id){var link=links.findByTelegramId(id).orElseThrow(()->error(HttpStatus.FORBIDDEN,"Compte non associé"));return mine(link.clientId);}
}