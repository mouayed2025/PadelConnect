package tn.padelconnect.tournament;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="tournament_matches")
public class TournamentMatch {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="tournament_id") Tournament tournament;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="team_a_id") Registration teamA;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="team_b_id") Registration teamB;
    @Column(nullable=false) LocalDateTime scheduledAt;
    @Column(nullable=false,length=80) String round;
    @Column(nullable=false,length=100) String court;
    Integer scoreA;
    Integer scoreB;
    protected TournamentMatch(){}
}
