package ma.enset.ebank.account;

import java.util.List;
 import jakarta.validation.Valid;
 import org.springframework.http.HttpStatus;
 import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/accounts")
 public class BankAccountController {
     private final BankAccountService service;
     public BankAccountController(BankAccountService service){this.service=service;}
     @GetMapping public List<BankAccount> all(@RequestParam(required=false) Long customerId){return customerId==null?service.all():service.byCustomer(customerId);}
     @GetMapping("/{id}") public AccountDetails one(@PathVariable String id){return service.one(id);}
     @PostMapping @ResponseStatus(HttpStatus.CREATED) public BankAccount create(@Valid @RequestBody AccountRequest r){return service.create(r);}
 }