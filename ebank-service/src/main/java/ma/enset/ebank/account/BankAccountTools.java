package ma.enset.ebank.account;

import java.math.BigDecimal;
 import java.util.List;
 import org.springframework.stereotype.Component;
 import org.springframework.ai.tool.annotation.Tool;
 import org.springframework.ai.tool.annotation.ToolParam;
 @Component
 public class BankAccountTools {
     private final BankAccountService service;
     public BankAccountTools(BankAccountService service){this.service=service;}
     @Tool(description="Lister les comptes bancaires fictifs, avec leur customerId") public List<BankAccount> getAllBankAccounts(){return service.all();}
     @Tool(description="Obtenir un compte bancaire et les détails de son titulaire") public AccountDetails getBankAccountById(@ToolParam(description="Identifiant du compte, par exemple ACC-001") String id){return service.one(id);}
     @Tool(description="Créer un compte fictif pour un client existant") public BankAccount saveBankAccount(BigDecimal balance,AccountType type,Long customerId){return service.create(new AccountRequest(balance,type,customerId));}
 }