package tn.padelconnect.tournament;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TournamentMatchRepository extends JpaRepository<TournamentMatch,Long>{
    List<TournamentMatch> findByTournament_IdOrderByScheduledAtAsc(Long tournamentId);
}
