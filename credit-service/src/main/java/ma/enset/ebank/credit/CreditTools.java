package ma.enset.ebank.credit;
import java.math.BigDecimal; import java.util.List; import org.springframework.ai.tool.annotation.Tool; import org.springframework.ai.tool.method.MethodToolCallbackProvider; import org.springframework.ai.tool.ToolCallbackProvider; import org.springframework.context.annotation.*;
@Configuration public class CreditTools {
 @Bean ToolCallbackProvider creditToolProvider(CreditService service){return MethodToolCallbackProvider.builder().toolObjects(new Tools(service)).build();}
 public static class Tools {private final CreditService s;public Tools(CreditService s){this.s=s;}
 @Tool(description="Associer un compte Telegram avec le code généré dans Angular") public String linkTelegram(long telegramId,String code){return s.bind(telegramId,code);}
 @Tool(description="Déposer la demande explicitement confirmée dans Telegram") public CreditService.View submitCredit(long telegramId,BigDecimal amount,int duration,String submissionId){return s.createTelegram(telegramId,amount,duration,submissionId);}
 @Tool(description="Consulter uniquement les demandes du compte Telegram associé") public List<CreditService.View> myCredits(long telegramId){return s.telegramMine(telegramId);}
 }
}