package ma.enset.ebank.credit;
import java.util.concurrent.TimeUnit; import org.apache.kafka.clients.admin.NewTopic; import org.springframework.kafka.config.TopicBuilder; import org.springframework.kafka.core.KafkaTemplate; import org.springframework.context.annotation.*; import org.springframework.scheduling.annotation.Scheduled; import org.slf4j.*;
@Configuration public class KafkaPublisher {
 private final OutboxRepository outbox;private final KafkaTemplate<String,String> kafka;private final Logger log=LoggerFactory.getLogger(getClass());
 public KafkaPublisher(OutboxRepository o,KafkaTemplate<String,String> k){outbox=o;kafka=k;}
 @Bean NewTopic creditCreated(){return TopicBuilder.name("credit.created").partitions(1).replicas(1).build();}
 @Bean NewTopic creditDecided(){return TopicBuilder.name("credit.decided").partitions(1).replicas(1).build();}
 @Scheduled(fixedDelay=2000) public void publish(){for(var e:outbox.findTop100ByOrderByCreatedAtAsc()){try{kafka.send(e.topic,e.reference,e.payload).get(15,TimeUnit.SECONDS);outbox.deleteById(e.eventId);}catch(Exception ex){log.warn("Kafka indisponible, événement conservé: {}",e.eventId);break;}}}
}