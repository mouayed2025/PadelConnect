package tn.padelconnect.tournament;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static tn.padelconnect.tournament.ApiModels.*;
import static tn.padelconnect.tournament.Tournament.*;

@Service
@Transactional(readOnly=true)
public class TournamentService {
    private static final Logger LOG=LoggerFactory.getLogger(TournamentService.class);
    private static final ZoneId TUNIS=ZoneId.of("Africa/Tunis");
    private final TournamentRepository tournaments;
    private final RegistrationRepository registrations;
    private final TournamentMatchRepository matches;
    private final ClubDirectory clubs;
    public TournamentService(TournamentRepository tournaments,RegistrationRepository registrations,
        TournamentMatchRepository matches,ClubDirectory clubs){
        this.tournaments=tournaments;this.registrations=registrations;this.matches=matches;this.clubs=clubs;
    }
    static LocalDate today(){return LocalDate.now(TUNIS);}
    private Tournament get(Long id){return tournaments.findById(id).orElseThrow(()->new BusinessException(404,"Tournoi introuvable."));}
    // Toutes les mutations verrouillent d'abord la même ligne tournoi ; le comptage et l'ajout
    // d'une inscription sont atomiques, y compris sur plusieurs instances du service.
    private Tournament locked(Long id){return tournaments.lock(id).orElseThrow(()->new BusinessException(404,"Tournoi introuvable."));}
    private boolean visible(Tournament t){return t.status!=Status.BROUILLON&&t.status!=Status.ANNULE;}
    private boolean open(Tournament t,long count){
        LocalDate d=today();
        return t.status==Status.OUVERT && !d.isBefore(t.registrationStart) &&
            !d.isAfter(t.registrationEnd)&&!d.isAfter(t.startDate)&&count<t.capacity;
    }
    private Summary summary(Tournament t,Actor a){
        long count=registrations.countByTournament_Id(t.id);
        return new Summary(t.id,t.name,t.clubId,t.clubName,t.city,t.registrationStart,t.registrationEnd,t.startDate,
            t.endDate,t.format,t.level,t.capacity,count,t.fee,t.conditions,t.rules,t.description,t.imageUrl,t.status,
            open(t,count),a.player()&&registrations.existsByTournament_IdAndPlayerId(t.id,a.id()));
    }
    public List<Summary> list(Actor a){return tournaments.findAll().stream().filter(this::visible)
        .sorted(Comparator.comparing((Tournament t)->t.startDate)).map(t->summary(t,a)).toList();}
    public List<Summary> manage(Actor a){a.requireManager();return tournaments.findAll().stream()
        .filter(t->a.manages(t.clubId)).sorted(Comparator.comparing((Tournament t)->t.startDate).reversed())
        .map(t->summary(t,a)).toList();}
    public List<Summary> mine(Actor a){a.requirePlayer();return tournaments.findAll().stream()
        .filter(t->registrations.existsByTournament_IdAndPlayerId(t.id,a.id())).sorted(Comparator.comparing(t->t.startDate))
        .map(t->summary(t,a)).toList();}
    public List<Club> clubs(Actor a){a.requireManager();return clubs.allowed(a);}
    public Detail detail(Long id,Actor a){
        Tournament t=get(id);
        if(!visible(t)&&!a.manages(t.clubId)&&!(a.player()&&registrations.existsByTournament_IdAndPlayerId(id,a.id())))
            throw new BusinessException(404,"Tournoi introuvable.");
        List<Registration> rs=registrations.findByTournament_IdOrderByRegisteredAtAsc(id);
        List<TournamentMatch> ms=matches.findByTournament_IdOrderByScheduledAtAsc(id);
        return new Detail(summary(t,a),rs.stream().map(r->new Team(r.id,r.teamName)).toList(),
            ms.stream().map(this::matchView).toList(),ranking(rs,ms));
    }
    private static void check(boolean condition,int code,String message){if(!condition)throw new BusinessException(code,message);}
    private void audit(Actor a,String action,Long tournamentId){
        LOG.info("tournament_action={} tournament_id={} actor={}",action,tournamentId,a.id().replaceAll("[\\r\\n]","_"));
    }
    private void validate(TournamentInput in){
        check(!in.registrationEnd().isBefore(in.registrationStart()),400,"La fin des inscriptions doit suivre leur ouverture.");
        check(!in.startDate().isBefore(in.registrationEnd()),400,"Les inscriptions doivent se terminer au plus tard au début du tournoi.");
        check(!in.endDate().isBefore(in.startDate()),400,"La fin du tournoi doit suivre sa date de début.");
        if(in.imageUrl()!=null&&!in.imageUrl().isBlank()){
            try{URI uri=URI.create(in.imageUrl());
                check("https".equalsIgnoreCase(uri.getScheme())&&uri.getHost()!=null&&uri.getUserInfo()==null,400,"La photo doit utiliser une adresse HTTPS.");
            }catch(IllegalArgumentException e){throw new BusinessException(400,"Adresse de photo invalide.");}
        }
    }
    private void copy(Tournament t,TournamentInput in,Club c){
        t.name=in.name().trim();t.clubId=c.id();t.clubName=c.name();t.city=c.city();
        t.registrationStart=in.registrationStart();t.registrationEnd=in.registrationEnd();t.startDate=in.startDate();t.endDate=in.endDate();
        t.format=in.format();t.level=in.level();t.capacity=in.capacity();t.fee=in.fee();
        t.conditions=in.conditions().trim();t.rules=in.rules().trim();
        t.description=in.description()==null?"":in.description().trim();t.imageUrl=in.imageUrl()==null?"":in.imageUrl().trim();
    }
    @Transactional
    public Summary create(TournamentInput in,Actor a){
        a.requireClub(in.clubId());validate(in);
        check(!in.startDate().isBefore(today()),400,"La date de début ne peut pas être passée.");
        Tournament t=new Tournament();copy(t,in,clubs.get(in.clubId()));
        tournaments.save(t);audit(a,"CREATE",t.id);return summary(t,a);
    }
    @Transactional
    public Summary update(Long id,TournamentInput in,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);a.requireClub(in.clubId());validate(in);
        check(Set.of(Status.BROUILLON,Status.OUVERT,Status.FERME).contains(t.status),409,"Ce tournoi ne peut plus être modifié.");
        long count=registrations.countByTournament_Id(id);
        check(in.capacity()>=count,409,"La capacité ne peut pas être inférieure au nombre d'équipes inscrites.");
        if(count>0){
            check(t.clubId.equals(in.clubId())&&t.format==in.format()&&t.level==in.level()&&t.fee.compareTo(in.fee())==0,409,
                "Après inscription, le club, le format, le niveau et le tarif ne sont plus modifiables.");
            check(t.conditions.equals(in.conditions().trim())&&t.rules.equals(in.rules().trim()),409,
                "Les conditions et le règlement acceptés ne peuvent plus être modifiés.");
        }
        for(TournamentMatch m:matches.findByTournament_IdOrderByScheduledAtAsc(id)){
            check(!m.scheduledAt.toLocalDate().isBefore(in.startDate())&&!m.scheduledAt.toLocalDate().isAfter(in.endDate()),409,
                "Le nouveau calendrier exclut un match déjà programmé.");
        }
        copy(t,in,clubs.get(in.clubId()));audit(a,"UPDATE",id);return summary(t,a);
    }
    @Transactional
    public Summary changeStatus(Long id,Status target,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);
        if(t.status==target)return summary(t,a);
        Set<Status> allowed=switch(t.status){
            case BROUILLON->Set.of(Status.OUVERT,Status.ANNULE);
            case OUVERT->Set.of(Status.FERME,Status.ANNULE);
            case FERME->Set.of(Status.OUVERT,Status.EN_COURS,Status.ANNULE);
            case EN_COURS->Set.of(Status.TERMINE,Status.ANNULE);
            default->Set.of();
        };
        check(allowed.contains(target),409,"Transition de statut impossible.");
        if(target==Status.OUVERT){
            check(!today().isAfter(t.registrationEnd),409,"La date limite d'inscription est dépassée.");
        }
        if(target==Status.EN_COURS){
            check(!today().isBefore(t.startDate)&&!today().isAfter(t.endDate),409,"Le tournoi doit se trouver dans sa période de déroulement.");
            check(registrations.countByTournament_Id(id)>=2,409,"Deux équipes au minimum sont nécessaires.");
        }
        if(target==Status.TERMINE){
            List<TournamentMatch> ms=matches.findByTournament_IdOrderByScheduledAtAsc(id);
            check(!ms.isEmpty()&&ms.stream().allMatch(m->m.scoreA!=null&&m.scoreB!=null),409,"Saisissez les résultats de tous les matchs avant la clôture.");
        }
        t.status=target;audit(a,"STATUS_"+target,id);return summary(t,a);
    }
    @Transactional
    public void delete(Long id,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);
        if(t.status==Status.BROUILLON&&registrations.countByTournament_Id(id)==0){
            tournaments.delete(t);audit(a,"DELETE_DRAFT",id);
        }else{
            check(t.status!=Status.TERMINE,409,"Un tournoi terminé doit rester dans l'historique.");
            t.status=Status.ANNULE;audit(a,"CANCEL",id);
        }
    }
    @Transactional
    public Participation register(Long id,RegistrationInput in,Actor a){
        a.requirePlayer();Tournament t=locked(id);
        check(!registrations.existsByTournament_IdAndPlayerId(id,a.id()),409,"Vous êtes déjà inscrit à ce tournoi.");
        check(open(t,registrations.countByTournament_Id(id)),409,"Les inscriptions sont fermées ou le tournoi est complet.");
        check(in.accepted(),400,"Acceptez les conditions et le règlement.");
        check(in.level()!=Level.TOUS&&(t.level==Level.TOUS||t.level==in.level()),400,"Le niveau déclaré ne correspond pas au tournoi.");
        String key=in.teamName().strip().toLowerCase(Locale.ROOT);
        check(!registrations.existsByTournament_IdAndTeamKey(id,key),409,"Ce nom d'équipe est déjà pris.");
        Registration r=new Registration();r.tournament=t;r.playerId=a.id();r.teamName=in.teamName().strip();r.teamKey=key;
        r.partnerName=in.partnerName().strip();r.level=in.level();r.registeredAt=Instant.now();
        registrations.save(r);audit(a,"REGISTER",id);return participation(r);
    }
    @Transactional
    public void withdraw(Long id,Actor a){
        a.requirePlayer();Tournament t=locked(id);
        check(t.status==Status.OUVERT&&!today().isAfter(t.registrationEnd)&&today().isBefore(t.startDate),409,
            "Vous ne pouvez plus annuler votre inscription.");
        Registration r=registrations.findByTournament_IdAndPlayerId(id,a.id()).orElseThrow(()->new BusinessException(404,"Inscription introuvable."));
        check(matches.findByTournament_IdOrderByScheduledAtAsc(id).stream().noneMatch(m->m.teamA.id.equals(r.id)||m.teamB.id.equals(r.id)),
            409,"Cette équipe est déjà programmée dans un match.");
        registrations.delete(r);audit(a,"WITHDRAW",id);
    }
    private Participation participation(Registration r){return new Participation(r.id,r.teamName,r.partnerName,r.level,r.registeredAt);}
    public List<Participation> participants(Long id,Actor a){
        Tournament t=get(id);a.requireClub(t.clubId);
        return registrations.findByTournament_IdOrderByRegisteredAtAsc(id).stream().map(this::participation).toList();
    }
    @Transactional
    public MatchView addMatch(Long id,MatchInput in,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);
        check(t.status==Status.FERME||t.status==Status.EN_COURS,409,"Fermez les inscriptions avant de programmer les matchs.");
        check(!in.teamAId().equals(in.teamBId()),400,"Sélectionnez deux équipes différentes.");
        Registration ra=registrations.findById(in.teamAId()).filter(r->r.tournament.id.equals(id)).orElseThrow(()->new BusinessException(400,"Équipe A invalide."));
        Registration rb=registrations.findById(in.teamBId()).filter(r->r.tournament.id.equals(id)).orElseThrow(()->new BusinessException(400,"Équipe B invalide."));
        LocalDate date=in.scheduledAt().toLocalDate();
        check(!date.isBefore(t.startDate)&&!date.isAfter(t.endDate),400,"Programmez le match dans la période du tournoi.");
        for(TournamentMatch m:matches.findByTournament_IdOrderByScheduledAtAsc(id)){
            if(m.scheduledAt.equals(in.scheduledAt())){
                boolean clash=List.of(m.teamA.id,m.teamB.id).contains(ra.id)||List.of(m.teamA.id,m.teamB.id).contains(rb.id);
                check(!clash&&!m.court.equalsIgnoreCase(in.court().strip()),409,"Une équipe ou ce terrain est déjà programmé à cette heure.");
            }
        }
        TournamentMatch m=new TournamentMatch();m.tournament=t;m.teamA=ra;m.teamB=rb;m.round=in.round().strip();
        m.scheduledAt=in.scheduledAt();m.court=in.court().strip();matches.save(m);audit(a,"ADD_MATCH_"+m.id,id);return matchView(m);
    }
    private TournamentMatch match(Long tournamentId,Long matchId){
        return matches.findById(matchId).filter(m->m.tournament.id.equals(tournamentId)).orElseThrow(()->new BusinessException(404,"Match introuvable."));
    }
    @Transactional
    public MatchView score(Long id,Long matchId,ScoreInput in,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);
        check(t.status==Status.EN_COURS,409,"La saisie des résultats est réservée au tournoi en cours.");
        TournamentMatch m=match(id,matchId);
        check(!m.scheduledAt.isAfter(LocalDateTime.now(TUNIS)),409,"Ce match n'a pas encore commencé.");
        check((in.scoreA()==2&&in.scoreB()<2)||(in.scoreB()==2&&in.scoreA()<2),400,"Score en sets : le vainqueur doit avoir 2 sets (2–0 ou 2–1).");
        m.scoreA=in.scoreA();m.scoreB=in.scoreB();audit(a,"SCORE_MATCH_"+matchId,id);return matchView(m);
    }
    @Transactional
    public void deleteMatch(Long id,Long matchId,Actor a){
        Tournament t=locked(id);a.requireClub(t.clubId);
        check(t.status==Status.FERME||t.status==Status.EN_COURS,409,"Le calendrier n'est plus modifiable.");
        TournamentMatch m=match(id,matchId);
        check(m.scoreA==null,409,"Impossible de supprimer un match dont le résultat existe.");
        matches.delete(m);audit(a,"DELETE_MATCH_"+matchId,id);
    }
    private MatchView matchView(TournamentMatch m){
        return new MatchView(m.id,m.teamA.id,m.teamA.teamName,m.teamB.id,m.teamB.teamName,m.scheduledAt,m.round,m.court,m.scoreA,m.scoreB);
    }
    private static class Stats{
        final Registration team;int played,wins,losses,difference;
        Stats(Registration team){this.team=team;}
        int points(){return wins*3;}
    }
    private List<Ranking> ranking(List<Registration> rs,List<TournamentMatch> ms){
        Map<Long,Stats> stats=rs.stream().collect(Collectors.toMap(r->r.id,Stats::new));
        for(TournamentMatch m:ms)if(m.scoreA!=null&&m.scoreB!=null){
            Stats a=stats.get(m.teamA.id),b=stats.get(m.teamB.id);a.played++;b.played++;
            a.difference+=m.scoreA-m.scoreB;b.difference+=m.scoreB-m.scoreA;
            if(m.scoreA>m.scoreB){a.wins++;b.losses++;}else{b.wins++;a.losses++;}
        }
        List<Stats> sorted=stats.values().stream().sorted(Comparator.comparingInt(Stats::points).reversed()
            .thenComparing(Comparator.comparingInt((Stats s)->s.difference).reversed()).thenComparing(s->s.team.teamName,String.CASE_INSENSITIVE_ORDER)).toList();
        List<Ranking> result=new ArrayList<>();int rank=0;
        for(Stats s:sorted)result.add(new Ranking(++rank,s.team.id,s.team.teamName,s.played,s.wins,s.losses,s.difference,s.points()));
        return result;
    }
}
