package ma.enset.ebank.account;

import org.springframework.cloud.openfeign.FallbackFactory;
 import org.springframework.stereotype.Component;
 import feign.FeignException;
 @Component
 public class CustomerFallbackFactory implements FallbackFactory<CustomerClient> {
     @Override public CustomerClient create(Throwable cause){
         return id -> {
             for(Throwable t=cause;t!=null;t=t.getCause()){
                 if(t instanceof FeignException.NotFound) return new Customer(id,"CLIENT_INTROUVABLE",null);
                 if(t.getCause()==t) break;
             }
             return new Customer(id,"SERVICE_CLIENT_INDISPONIBLE",null);
         };
     }
 }