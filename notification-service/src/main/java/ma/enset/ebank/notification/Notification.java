package ma.enset.ebank.notification;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="credit_notification") public class Notification { @Id public String eventId; public String clientId; public String reference; public String status; @Column(length=1000) public String reason; public Instant createdAt; protected Notification(){} }