package ma.enset.ebank.credit;
import java.util.*; import java.time.Instant; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType;
public interface CreditRepository extends JpaRepository<Credit,String> {
 List<Credit> findByClientIdOrderByCreatedAtDesc(String clientId); Optional<Credit> findByReferenceAndClientId(String reference,String clientId); Optional<Credit> findBySubmissionId(String submissionId);
 List<Credit> findAllByOrderByCreatedAtDesc(); List<Credit> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(Instant from,Instant to);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select c from Credit c where c.reference=:ref") Optional<Credit> lockByReference(@Param("ref") String ref);
}