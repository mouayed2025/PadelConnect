package tn.padelconnect.tournament;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import static tn.padelconnect.tournament.Tournament.*;

public final class ApiModels {
    public record Club(Long id,String name,String city){}
    public record TournamentInput(
        @NotBlank @Size(max=120) String name,
        @NotNull @Positive Long clubId,
        @NotNull LocalDate registrationStart, @NotNull LocalDate registrationEnd,
        @NotNull LocalDate startDate,@NotNull LocalDate endDate,
        @NotNull Format format,@NotNull Level level,
        @NotNull @Min(2) @Max(128) Integer capacity,
        @NotNull @DecimalMin("0.0") @Digits(integer=7,fraction=3) BigDecimal fee,
        @NotBlank @Size(max=2000) String conditions,
        @NotBlank @Size(max=2000) String rules,
        @Size(max=2000) String description,
        @Size(max=1000) String imageUrl
    ){}
    public record RegistrationInput(
        @NotBlank @Size(max=80) String teamName,
        @NotBlank @Size(max=120) String partnerName,
        @NotNull Level level,
        @AssertTrue(message="Vous devez accepter les conditions et le règlement.") boolean accepted
    ){}
    public record StatusInput(@NotNull Status status){}
    public record MatchInput(@NotNull @Positive Long teamAId,@NotNull @Positive Long teamBId,
        @NotNull LocalDateTime scheduledAt,@NotBlank @Size(max=80) String round,
        @NotBlank @Size(max=100) String court){}
    public record ScoreInput(@NotNull @Min(0) @Max(2) Integer scoreA,@NotNull @Min(0) @Max(2) Integer scoreB){}
    public record Summary(Long id,String name,Long clubId,String clubName,String city,
        LocalDate registrationStart,LocalDate registrationEnd,LocalDate startDate,LocalDate endDate,
        Format format,Level level,int capacity,long registered,BigDecimal fee,
        String conditions,String rules,String description,String imageUrl,Status status,
        boolean registrationOpen, boolean alreadyRegistered){}
    public record Team(Long id,String teamName){}
    public record Participation(Long id,String teamName,String partnerName,Level level,Instant registeredAt){}
    public record MatchView(Long id,Long teamAId,String teamA,Long teamBId,String teamB,
        LocalDateTime scheduledAt,String round,String court,Integer scoreA,Integer scoreB){}
    public record Ranking(int rank,Long teamId,String teamName,int played,int wins,int losses,int setsDifference,int points){}
    public record Detail(Summary tournament,List<Team> teams,List<MatchView> matches,List<Ranking> ranking){}
    public record ErrorResponse(String message){}
    private ApiModels(){}
}
