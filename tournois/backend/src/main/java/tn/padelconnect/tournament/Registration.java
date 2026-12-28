package tn.padelconnect.tournament;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="tournament_registrations", uniqueConstraints={
    @UniqueConstraint(name="uk_tournament_player",columnNames={"tournament_id","player_id"}),
    @UniqueConstraint(name="uk_tournament_team",columnNames={"tournament_id","team_key"})
})
public class Registration {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="tournament_id") Tournament tournament;
    @Column(name="player_id",nullable=false,length=200) String playerId;
    @Column(nullable=false,length=80) String teamName;
    @Column(name="team_key",nullable=false,length=80) String teamKey;
    @Column(nullable=false,length=120) String partnerName;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Tournament.Level level;
    @Column(nullable=false) Instant registeredAt;
    protected Registration(){}
}
