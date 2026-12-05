package ma.enset.ebank.credit;
import java.time.Instant; import java.util.*; import org.springframework.web.bind.annotation.*; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt;
@RestController @RequestMapping("/api") public class CreditController {
 private final CreditService s; public CreditController(CreditService s){this.s=s;}
 @PostMapping("/client/credits") CreditService.View create(@AuthenticationPrincipal Jwt j,@RequestBody CreditService.Deposit d){return s.createAngular(j.getSubject(),d);}
 @GetMapping("/client/credits") List<CreditService.View> mine(@AuthenticationPrincipal Jwt j){return s.mine(j.getSubject());}
 @GetMapping("/client/credits/{ref}") CreditService.View one(@AuthenticationPrincipal Jwt j,@PathVariable String ref){return s.one(j.getSubject(),ref);}
 @PostMapping("/client/telegram/code") Map<String,String> code(@AuthenticationPrincipal Jwt j){return Map.of("code",s.issueCode(j.getSubject()));}
 @GetMapping("/client/telegram") Map<String,Boolean> link(@AuthenticationPrincipal Jwt j){return Map.of("linked",s.linked(j.getSubject()));}
 @GetMapping("/advisor/credits") List<CreditService.View> all(@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to){return s.all(from,to);}
 @GetMapping("/advisor/dashboard") CreditService.Dashboard dashboard(@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to){return s.dashboard(from,to);}
 @PostMapping("/advisor/credits/{ref}/decision") CreditService.View decision(@AuthenticationPrincipal Jwt j,@PathVariable String ref,@RequestBody CreditService.Decision d){return s.decide(ref,j.getSubject(),d);}
}