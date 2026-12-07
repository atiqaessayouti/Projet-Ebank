package ma.enset.ebank.notification;
import java.time.Instant; import com.fasterxml.jackson.databind.*; import org.springframework.kafka.annotation.KafkaListener; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.apache.kafka.clients.consumer.ConsumerRecord;
@Service public class NotificationConsumer {
 private final NotificationRepository repo;private final ObjectMapper mapper;public NotificationConsumer(NotificationRepository r,ObjectMapper m){repo=r;mapper=m;}
 @KafkaListener(topics="credit.decided") @Transactional public void consume(ConsumerRecord<String,String> record) throws Exception {
 var j=mapper.readTree(record.value());String id=j.path("eventId").asText();String ref=j.path("reference").asText();String client=j.path("clientId").asText();String status=j.path("status").asText();if(id.isBlank()||client.isBlank()||ref.isBlank()||!ref.equals(record.key())||!"DECIDED".equals(j.path("type").asText())||!("ACCEPTEE".equals(status)||"REFUSEE".equals(status)))throw new IllegalArgumentException("Événement invalide");
 if(repo.existsById(id))return;var n=new Notification();n.eventId=id;n.clientId=client;n.reference=ref;n.status=status;n.reason=j.path("reason").asText();n.createdAt=Instant.now();repo.saveAndFlush(n);
 }
}