package tn.padelconnect.tournament;
import java.math.BigDecimal;
import java.time.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import static tn.padelconnect.tournament.Tournament.*;

@Component @Profile("demo")
@ConditionalOnProperty(name="app.seed",havingValue="true",matchIfMissing=true)
class DemoData implements ApplicationRunner {
    private final TournamentRepository tournaments;
    private final RegistrationRepository registrations;
    private final TournamentMatchRepository matches;
    private final ClubDirectory clubs;
    DemoData(TournamentRepository tournaments,RegistrationRepository registrations,TournamentMatchRepository matches,ClubDirectory clubs){
        this.tournaments=tournaments;this.registrations=registrations;this.matches=matches;this.clubs=clubs;
    }
    @Override @Transactional
    public void run(ApplicationArguments args){
        if(tournaments.count()>0)return;
        LocalDate now=TournamentService.today();
        Tournament a=create("Open Padel Tabarka",1L,Level.INTERMEDIAIRE,Format.POULES,16,"60",Status.OUVERT,now.plusDays(14),now.plusDays(15));
        seed(a,"Les Aces","Team Smash","Padel Stars","Double Impact","Les Volleys","Club Winners");
        Tournament b=create("Tunis Padel Cup",2L,Level.TOUS,Format.ELIMINATION_DIRECTE,12,"80",Status.OUVERT,now.plusDays(21),now.plusDays(22));
        seed(b,"Tunis Aces","Top Spin","Net Masters");
        Tournament c=create("Challenge Côte Padel",3L,Level.DEBUTANT,Format.MIXTE,8,"40",Status.OUVERT,now.plusDays(28),now.plusDays(29));
        seed(c,"Côte Duo","Sun Smash");
        Tournament d=create("Masters Padel Arena",2L,Level.AVANCE,Format.POULES,8,"90",Status.EN_COURS,now.minusDays(1),now.plusDays(1));
        Registration[] teams=seed(d,"Team Alpha","Team Nova","Golden Smash","Les Champions");
        match(d,teams[0],teams[1],now.minusDays(1).atTime(9,0),"Poule A","Terrain 1",2,1);
        match(d,teams[2],teams[3],now.minusDays(1).atTime(10,30),"Poule A","Terrain 2",0,2);
        match(d,teams[0],teams[3],now.plusDays(1).atTime(14,0),"Poule A","Terrain 1",null,null);
        Tournament e=create("Tournoi des clubs",1L,Level.TOUS,Format.POULES,8,"50",Status.TERMINE,now.minusDays(15),now.minusDays(14));
        Registration[] finished=seed(e,"Les Raquettes","Padel Force","Green Team");
        match(e,finished[0],finished[1],e.startDate.atTime(10,0),"Poule unique","Terrain 1",2,0);
        match(e,finished[0],finished[2],e.endDate.atTime(10,0),"Poule unique","Terrain 1",2,1);
        match(e,finished[1],finished[2],e.endDate.atTime(15,0),"Poule unique","Terrain 2",1,2);
        create("Coupe de printemps",1L,Level.TOUS,Format.MIXTE,16,"70",Status.BROUILLON,now.plusDays(60),now.plusDays(61));
    }
    private Tournament create(String name,long clubId,Level level,Format format,int capacity,String fee,Status status,LocalDate start,LocalDate end){
        var club=clubs.get(clubId);Tournament t=new Tournament();
        t.name=name;t.clubId=clubId;t.clubName=club.name();t.city=club.city();t.format=format;t.level=level;
        t.capacity=capacity;t.fee=new BigDecimal(fee);t.status=status;t.startDate=start;t.endDate=end;
        t.registrationStart=start.minusDays(35);t.registrationEnd=start.minusDays(1);
        t.conditions="Inscription en double. Chaque équipe est composée de deux joueurs du niveau indiqué. Merci d'arriver 15 minutes avant le match.";
        t.rules="Match au meilleur des trois sets. Une victoire rapporte 3 points. Respect du matériel, des adversaires et des horaires.";
        t.description="Venez partager votre passion du padel et défier d'autres équipes dans une ambiance sportive et conviviale.";
        t.imageUrl="";return tournaments.save(t);
    }
    private Registration[] seed(Tournament t,String... names){
        Registration[] result=new Registration[names.length];
        for(int i=0;i<names.length;i++){
            Registration r=new Registration();r.tournament=t;r.playerId="demo-"+t.id+"-"+i;
            r.teamName=names[i];r.teamKey=r.teamName.toLowerCase(java.util.Locale.ROOT);
            r.partnerName="Partenaire démo "+(i+1);r.level=t.level==Level.TOUS?Level.INTERMEDIAIRE:t.level;
            r.registeredAt=Instant.now().minusSeconds(86400L+i);result[i]=registrations.save(r);
        }return result;
    }
    private void match(Tournament t,Registration a,Registration b,LocalDateTime date,String round,String court,Integer sa,Integer sb){
        TournamentMatch m=new TournamentMatch();m.tournament=t;m.teamA=a;m.teamB=b;m.scheduledAt=date;m.round=round;m.court=court;m.scoreA=sa;m.scoreB=sb;matches.save(m);
    }
}
