package tn.padelconnect.tournament;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface TournamentRepository extends JpaRepository<Tournament,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Tournament t where t.id=:id")
    Optional<Tournament> lock(@Param("id") Long id);
}
