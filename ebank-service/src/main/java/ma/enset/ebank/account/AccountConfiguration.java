package ma.enset.ebank.account;

import java.math.BigDecimal;
 import java.time.Instant;
 import org.springframework.context.annotation.*;
 import org.springframework.boot.CommandLineRunner;
 import org.springframework.ai.tool.ToolCallbackProvider;
 import org.springframework.ai.tool.method.MethodToolCallbackProvider;
 @Configuration
 public class AccountConfiguration {
     @Bean ToolCallbackProvider accountToolProvider(BankAccountTools tools){return MethodToolCallbackProvider.builder().toolObjects(tools).build();}
     @Bean CommandLineRunner initAccounts(BankAccountRepository repo){return args->{
         for(int i=1;i<=3;i++) for(int j=1;j<=2;j++){
             int n=(i-1)*2+j;
             repo.save(new BankAccount("ACC-%03d".formatted(n),BigDecimal.valueOf(n*1000L),Instant.now(),j==1?AccountType.CURRENT_ACCOUNT:AccountType.SAVING_ACCOUNT,(long)i));
         }
     };}
 }