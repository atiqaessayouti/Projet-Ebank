package ma.enset.ebank.customer;

import org.springframework.context.annotation.*;
 import org.springframework.boot.CommandLineRunner;
 import org.springframework.ai.tool.ToolCallbackProvider;
 import org.springframework.ai.tool.method.MethodToolCallbackProvider;
 @Configuration
 public class CustomerConfiguration {
     @Bean ToolCallbackProvider customerToolProvider(CustomerTools tools){return MethodToolCallbackProvider.builder().toolObjects(tools).build();}
     @Bean CommandLineRunner initCustomers(CustomerRepository repo){return args->{
         repo.save(new Customer("Client Demo A","a@example.test"));
         repo.save(new Customer("Client Demo B","b@example.test"));
         repo.save(new Customer("Client Demo C","c@example.test"));
     };}
 }