package ma.enset.ebank.customer;

import org.junit.jupiter.api.Test;
 import static org.junit.jupiter.api.Assertions.*;
 import static org.mockito.Mockito.*;
 import org.springframework.web.server.ResponseStatusException;
 import java.util.Optional;
 class CustomerServiceTest {
     private final CustomerRepository repo=mock(CustomerRepository.class);
     private final CustomerService service=new CustomerService(repo);
     @Test void findExistingCustomer(){Customer c=new Customer("Demo","demo@example.test");when(repo.findById(1L)).thenReturn(Optional.of(c));assertSame(c,service.one(1L));}
     @Test void missingCustomer(){when(repo.findById(99L)).thenReturn(Optional.empty());assertEquals(404,assertThrows(ResponseStatusException.class,()->service.one(99L)).getStatusCode().value());}
     @Test void rejectInvalidEmail(){assertThrows(ResponseStatusException.class,()->service.create(new CustomerRequest("Demo","invalid")));verifyNoInteractions(repo);}
 }