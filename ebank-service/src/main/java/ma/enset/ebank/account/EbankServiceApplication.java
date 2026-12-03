package ma.enset.ebank.account;

import org.springframework.boot.SpringApplication;
 import org.springframework.boot.autoconfigure.SpringBootApplication;
 import org.springframework.cloud.openfeign.EnableFeignClients;
@EnableFeignClients
 @SpringBootApplication
 public class EbankServiceApplication {
     public static void main(String[] args) { SpringApplication.run(EbankServiceApplication.class, args); }
 }