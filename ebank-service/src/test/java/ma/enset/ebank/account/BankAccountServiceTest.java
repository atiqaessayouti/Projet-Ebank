package ma.enset.ebank.account;

import org.junit.jupiter.api.Test;
 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.Mockito.*;
 import java.math.BigDecimal;
 import java.time.Instant;
 import java.util.Optional;
 import org.springframework.web.server.ResponseStatusException;
 class BankAccountServiceTest {
     private final BankAccountRepository repo=mock(BankAccountRepository.class);
     private final CustomerClient client=mock(CustomerClient.class);
     private final BankAccountService service=new BankAccountService(repo,client);
     @Test void accountWithCustomer(){BankAccount a=new BankAccount("ACC-001",BigDecimal.TEN,Instant.now(),AccountType.CURRENT_ACCOUNT,1L);Customer c=new Customer(1L,"Demo","demo@example.test");when(repo.findById("ACC-001")).thenReturn(Optional.of(a));when(client.findCustomerById(1L)).thenReturn(c);assertEquals(c,service.one("ACC-001").customer());}
     @Test void fallbackPreservesAccount(){BankAccount a=new BankAccount("ACC-001",BigDecimal.TEN,Instant.now(),AccountType.CURRENT_ACCOUNT,1L);when(repo.findById("ACC-001")).thenReturn(Optional.of(a));when(client.findCustomerById(1L)).thenReturn(new CustomerFallbackFactory().create(new RuntimeException()).findCustomerById(1L));assertEquals("SERVICE_CLIENT_INDISPONIBLE",service.one("ACC-001").customer().name());}
     @Test void refuseCreationWhenCustomerUnavailable(){when(client.findCustomerById(1L)).thenReturn(new Customer(1L,"SERVICE_CLIENT_INDISPONIBLE",null));assertEquals(503,assertThrows(ResponseStatusException.class,()->service.create(new AccountRequest(BigDecimal.TEN,AccountType.CURRENT_ACCOUNT,1L))).getStatusCode().value());verifyNoInteractions(repo);}
 }