package ma.enset.ebank.customer;

import java.util.List;
 import jakarta.validation.Valid;
 import org.springframework.http.HttpStatus;
 import org.springframework.web.bind.annotation.*;
 @RestController @RequestMapping("/customers")
 public class CustomerController {
     private final CustomerService service;
     public CustomerController(CustomerService service){this.service=service;}
     @GetMapping public List<Customer> all(){return service.all();}
     @GetMapping("/{id}") public Customer one(@PathVariable Long id){return service.one(id);}
     @PostMapping @ResponseStatus(HttpStatus.CREATED) public Customer create(@Valid @RequestBody CustomerRequest r){return service.create(r);}
 }