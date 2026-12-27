package tn.padelconnect.tournament;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="tournaments")
public class Tournament {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false,length=120) String name;
    @Column(nullable=false) Long clubId;
    @Column(nullable=false,length=120) String clubName;
    @Column(nullable=false,length=100) String city;
    @Column(nullable=false) LocalDate registrationStart;
    @Column(nullable=false) LocalDate registrationEnd;
    @Column(nullable=false) LocalDate startDate;
    @Column(nullable=false) LocalDate endDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Format format;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Level level;
    @Column(nullable=false) int capacity;
    @Column(nullable=false,precision=10,scale=3) BigDecimal fee;
    @Column(nullable=false,length=2000) String conditions;
    @Column(nullable=false,length=2000) String rules;
    @Column(length=2000) String description;
    @Column(length=1000) String imageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable=false) Status status=Status.BROUILLON;
    @Version Long version;

    public enum Format { POULES, ELIMINATION_DIRECTE, MIXTE }
    public enum Level { TOUS, DEBUTANT, INTERMEDIAIRE, AVANCE }
    public enum Status { BROUILLON, OUVERT, FERME, EN_COURS, TERMINE, ANNULE }
    protected Tournament() {}
}
