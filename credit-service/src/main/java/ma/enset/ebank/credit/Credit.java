package ma.enset.ebank.credit;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="credit_request") public class Credit {
 @Id public String reference; @Column(nullable=false) public String clientId; @Column(nullable=false,precision=14,scale=2) public BigDecimal amount; public int duration; public String channel; public String status; public Instant createdAt; public Instant decidedAt; @Column(length=1000) public String reason; public String advisorId;
 @Column(unique=true) public String submissionId;
 protected Credit(){} 
}