package ma.enset.ebank.account;

import java.util.*;
 import java.time.Instant;
 import java.math.BigDecimal;
 import org.springframework.stereotype.Service;
 import org.springframework.web.server.ResponseStatusException;
 import org.springframework.http.HttpStatus;
 @Service
 public class BankAccountService {
     private final BankAccountRepository repo; private final CustomerClient client;
     public BankAccountService(BankAccountRepository repo,CustomerClient client){this.repo=repo;this.client=client;}
     public List<BankAccount> all(){return repo.findAll();}
     public List<BankAccount> byCustomer(Long id){return repo.findByCustomerId(id);}
     public AccountDetails one(String id){
         BankAccount account=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte introuvable"));
         return new AccountDetails(account,client.findCustomerById(account.getCustomerId()));
     }
     public BankAccount create(AccountRequest r){
         if(r.balance()==null || r.balance().signum()<0 || r.balance().scale()>2 || r.balance().precision()-r.balance().scale()>17 || r.type()==null || r.customerId()==null || r.customerId()<1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte invalide");
         Customer customer=client.findCustomerById(r.customerId());
         if(customer==null || customer.email()==null){
             if(customer!=null && "CLIENT_INTROUVABLE".equals(customer.name())) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Client introuvable");
             throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Impossible de vérifier le client");
         }
         return repo.save(new BankAccount(UUID.randomUUID().toString(),r.balance(),Instant.now(),r.type(),r.customerId()));
     }
 }