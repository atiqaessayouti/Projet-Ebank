package ma.enset.ebank.credit;
import java.util.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType;
public interface TelegramLinkRepository extends JpaRepository<TelegramLink,String> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select l from TelegramLink l where l.codeHash=:code") Optional<TelegramLink> lockByCode(@Param("code") String code);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select l from TelegramLink l where l.telegramId=:id") Optional<TelegramLink> lockByTelegramId(@Param("id") Long id);
 Optional<TelegramLink> findByTelegramId(Long id);
}