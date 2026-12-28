package tn.padelconnect.tournament;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RegistrationRepository extends JpaRepository<Registration,Long> {
    List<Registration> findByTournament_IdOrderByRegisteredAtAsc(Long tournamentId);
    long countByTournament_Id(Long tournamentId);
    boolean existsByTournament_IdAndPlayerId(Long tournamentId,String playerId);
    boolean existsByTournament_IdAndTeamKey(Long tournamentId,String teamKey);
    Optional<Registration> findByTournament_IdAndPlayerId(Long tournamentId,String playerId);
}
