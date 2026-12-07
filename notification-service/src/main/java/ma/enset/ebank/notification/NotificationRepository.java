package ma.enset.ebank.notification;
import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<Notification,String>{List<Notification> findByClientIdOrderByCreatedAtDesc(String id);}