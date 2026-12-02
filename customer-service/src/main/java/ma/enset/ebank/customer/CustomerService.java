package ma.enset.ebank.customer;

import java.util.List;
 import org.springframework.stereotype.Service;
 import org.springframework.web.server.ResponseStatusException;
 import org.springframework.http.HttpStatus;
 @Service
 public class CustomerService {
     private final CustomerRepository repo;
     public CustomerService(CustomerRepository repo){this.repo=repo;}
     public List<Customer> all(){return repo.findAll();}
     public Customer one(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Client introuvable"));}
     public Customer create(CustomerRequest r){
         if(r.name()==null || r.name().isBlank() || r.email()==null || !r.email().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nom ou email invalide");
         return repo.save(new Customer(r.name(),r.email()));
     }
 }