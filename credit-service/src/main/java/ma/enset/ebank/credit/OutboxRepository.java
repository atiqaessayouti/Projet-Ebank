package ma.enset.ebank.credit;
import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface OutboxRepository extends JpaRepository<OutboxEvent,String> { List<OutboxEvent> findTop100ByOrderByCreatedAtAsc(); }