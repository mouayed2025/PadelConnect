package tn.padelconnect.tournament;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import static tn.padelconnect.tournament.ApiModels.*;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {
    private final TournamentService service;
    TournamentController(TournamentService service){this.service=service;}
    @GetMapping List<Summary> list(Authentication a){return service.list(Actor.from(a));}
    @GetMapping("/manage") List<Summary> manage(Authentication a){return service.manage(Actor.from(a));}
    @GetMapping("/mine") List<Summary> mine(Authentication a){return service.mine(Actor.from(a));}
    @GetMapping("/clubs") List<Club> clubs(Authentication a){return service.clubs(Actor.from(a));}
    @GetMapping("/{id}") Detail detail(@PathVariable Long id,Authentication a){return service.detail(id,Actor.from(a));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Summary create(@Valid @RequestBody TournamentInput input,Authentication a){return service.create(input,Actor.from(a));}
    @PutMapping("/{id}") Summary update(@PathVariable Long id,@Valid @RequestBody TournamentInput input,Authentication a){return service.update(id,input,Actor.from(a));}
    @PatchMapping("/{id}/status") Summary status(@PathVariable Long id,@Valid @RequestBody StatusInput input,Authentication a){return service.changeStatus(id,input.status(),Actor.from(a));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id,Authentication a){service.delete(id,Actor.from(a));}
    @PostMapping("/{id}/registrations") @ResponseStatus(HttpStatus.CREATED)
    Participation register(@PathVariable Long id,@Valid @RequestBody RegistrationInput input,Authentication a){return service.register(id,input,Actor.from(a));}
    @DeleteMapping("/{id}/registrations/me") @ResponseStatus(HttpStatus.NO_CONTENT)
    void withdraw(@PathVariable Long id,Authentication a){service.withdraw(id,Actor.from(a));}
    @GetMapping("/{id}/registrations") List<Participation> participants(@PathVariable Long id,Authentication a){return service.participants(id,Actor.from(a));}
    @PostMapping("/{id}/matches") @ResponseStatus(HttpStatus.CREATED)
    MatchView addMatch(@PathVariable Long id,@Valid @RequestBody MatchInput input,Authentication a){return service.addMatch(id,input,Actor.from(a));}
    @PatchMapping("/{id}/matches/{matchId}/score")
    MatchView score(@PathVariable Long id,@PathVariable Long matchId,@Valid @RequestBody ScoreInput input,Authentication a){return service.score(id,matchId,input,Actor.from(a));}
    @DeleteMapping("/{id}/matches/{matchId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteMatch(@PathVariable Long id,@PathVariable Long matchId,Authentication a){service.deleteMatch(id,matchId,Actor.from(a));}
}
