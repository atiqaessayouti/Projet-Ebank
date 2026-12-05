package ma.enset.ebank.credit;
import jakarta.persistence.*; import java.time.Instant;
@Entity public class TelegramLink { @Id public String clientId; @Column(unique=true) public String codeHash; public Instant expiresAt; @Column(unique=true) public Long telegramId; protected TelegramLink(){} TelegramLink(String clientId){this.clientId=clientId;} }