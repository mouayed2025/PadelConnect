package tn.padelconnect.tournament;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.*;
import static tn.padelconnect.tournament.ApiModels.*;

@Component
public class ClubDirectory {
    private final Map<Long,Club> clubs=new LinkedHashMap<>();
    // Remplacer l'annuaire configurable par l'API du microservice Terrain lors de l'intégration.
    public ClubDirectory(@Value("${app.clubs:}") String catalog) {
        if(!catalog.isBlank()) for(String entry:catalog.split(";")){
            String[] parts=entry.split("\\|",-1);
            if(parts.length!=3 || parts[1].isBlank() || parts[2].isBlank())
                throw new IllegalArgumentException("app.clubs : id|nom|ville;...");
            long id=Long.parseLong(parts[0]); clubs.put(id,new Club(id,parts[1],parts[2]));
        }
    }
    public Club get(Long id){
        Club c=clubs.get(id);
        if(c==null) throw new BusinessException(404,"Club inconnu.");
        return c;
    }
    public List<Club> allowed(Actor a){return clubs.values().stream().filter(c->a.manages(c.id())).toList();}
}
