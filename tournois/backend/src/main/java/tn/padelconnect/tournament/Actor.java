package tn.padelconnect.tournament;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

record Actor(String id,Set<String> roles,Set<Long> clubIds) {
    static Actor from(Authentication auth){
        if(auth==null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName()))
            return new Actor("",Set.of(),Set.of());
        Set<String> roles=new HashSet<>();
        auth.getAuthorities().forEach(a->roles.add(a.getAuthority()));
        Set<Long> clubs=new HashSet<>();
        if(auth instanceof JwtAuthenticationToken token){
            Object raw=token.getToken().getClaims().get("club_ids");
            if(raw instanceof Collection<?> list) for(Object item:list) {
                try{clubs.add(Long.parseLong(String.valueOf(item)));}catch(NumberFormatException ignored){}
            }
        } else {
            // Uniquement les comptes locaux du profil demo (Basic).
            if(auth.getName().equals("gerant")) clubs.addAll(List.of(1L,2L));
            if(auth.getName().equals("autre-gerant")) clubs.add(3L);
        }
        return new Actor(auth.getName(),Set.copyOf(roles),Set.copyOf(clubs));
    }
    boolean manages(Long clubId){return roles.contains("ROLE_GERANT")&&clubIds.contains(clubId);}
    boolean manager(){return roles.contains("ROLE_GERANT");}
    boolean player(){return roles.contains("ROLE_JOUEUR");}
    void requireManager(){if(!manager())throw new BusinessException(403,"Accès réservé aux gérants.");}
    void requireClub(Long club){if(!manages(club))throw new BusinessException(403,"Ce club ne fait pas partie de votre périmètre.");}
    void requirePlayer(){if(!player())throw new BusinessException(403,"Accès réservé aux joueurs.");}
}
