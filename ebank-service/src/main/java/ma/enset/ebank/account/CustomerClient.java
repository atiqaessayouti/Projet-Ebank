package ma.enset.ebank.account;

import org.springframework.cloud.openfeign.FeignClient;
 import org.springframework.web.bind.annotation.*;
 @FeignClient(name="customer-service",fallbackFactory=CustomerFallbackFactory.class)
 public interface CustomerClient {
     @GetMapping("/customers/{id}") Customer findCustomerById(@PathVariable("id") Long id);
 }