package ma.enset.ebank.customer;

import java.util.List;
 import org.springframework.stereotype.Component;
 import org.springframework.ai.tool.annotation.Tool;
 import org.springframework.ai.tool.annotation.ToolParam;
 @Component
 public class CustomerTools {
     private final CustomerService service;
     public CustomerTools(CustomerService service){this.service=service;}
     @Tool(description="Lister les clients fictifs de la banque") public List<Customer> getAllCustomers(){return service.all();}
     @Tool(description="Trouver un client par identifiant") public Customer findCustomerById(@ToolParam(description="Identifiant numérique du client") Long id){return service.one(id);}
     @Tool(description="Créer un client fictif avec son nom et son email") public Customer saveCustomer(String name,String email){return service.create(new CustomerRequest(name,email));}
 }