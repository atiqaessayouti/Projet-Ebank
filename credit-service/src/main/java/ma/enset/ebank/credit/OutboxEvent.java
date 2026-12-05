package ma.enset.ebank.credit;
import jakarta.persistence.*; import java.time.Instant;
@Entity public class OutboxEvent { @Id public String eventId; public String reference; public String topic; @Lob public String payload; public Instant createdAt; protected OutboxEvent(){} }