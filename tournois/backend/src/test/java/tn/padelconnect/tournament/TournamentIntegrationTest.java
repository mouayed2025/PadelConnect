package tn.padelconnect.tournament;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.http.MediaType;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static tn.padelconnect.tournament.ApiModels.*;
import static tn.padelconnect.tournament.Tournament.*;

@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:tournament_tests;DB_CLOSE_DELAY=-1;MODE=MySQL","spring.jpa.hibernate.ddl-auto=create-drop","app.seed=false"})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class TournamentIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired TournamentService service;
    @Autowired TournamentRepository tournaments;
    @Autowired RegistrationRepository registrations;
    @Autowired TournamentMatchRepository matches;
    final Actor manager=new Actor("test-manager",Set.of("ROLE_GERANT"),Set.of(1L));
    Actor player(String id){return new Actor(id,Set.of("ROLE_JOUEUR"),Set.of());}
    TournamentInput input(int capacity,Long clubId){
        LocalDate d=TournamentService.today();
        return new TournamentInput("Open test",clubId,d.minusDays(1),d.plusDays(2),d.plusDays(3),d.plusDays(4),
            Format.POULES,Level.TOUS,capacity,new BigDecimal("60.000"),"En double","2 sets gagnants","Test","");
    }
    @BeforeEach void clear(){matches.deleteAll();registrations.deleteAll();tournaments.deleteAll();}
    long open(int capacity){long id=service.create(input(capacity,1L),manager).id();service.changeStatus(id,Status.OUVERT,manager);return id;}
    RegistrationInput team(String name){return new RegistrationInput(name,"Partenaire",Level.INTERMEDIAIRE,true);}
    @Test void creationAndPublication()throws Exception{
        var created=mvc.perform(post("/api/tournaments").with(httpBasic("gerant","demo1234"))
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(input(8,1L))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("BROUILLON"))
            .andReturn().getResponse().getContentAsString();
        long id=json.readTree(created).path("id").asLong();
        mvc.perform(get("/api/tournaments")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(patch("/api/tournaments/{id}/status",id).with(httpBasic("gerant","demo1234"))
            .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"OUVERT\"}")).andExpect(status().isOk());
        mvc.perform(get("/api/tournaments")).andExpect(jsonPath("$.length()").value(1));
    }
    @Test void playerCannotCreateAndManagerCannotEditAnotherClub()throws Exception{
        mvc.perform(post("/api/tournaments").with(httpBasic("joueur","demo1234"))
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(input(8,1L)))).andExpect(status().isForbidden());
        long id=open(8);
        mvc.perform(put("/api/tournaments/{id}",id).with(httpBasic("autre-gerant","demo1234"))
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(input(8,1L)))).andExpect(status().isForbidden());
        mvc.perform(get("/api/tournaments/manage").with(httpBasic("autre-gerant","demo1234"))).andExpect(jsonPath("$.length()").value(0));
    }
    @Test void rejectsInvalidDates(){
        var in=input(8,1L);
        var invalid=new TournamentInput(in.name(),in.clubId(),in.registrationEnd(),in.registrationStart(),in.startDate(),in.endDate(),
            in.format(),in.level(),in.capacity(),in.fee(),in.conditions(),in.rules(),in.description(),in.imageUrl());
        assertEquals(400,assertThrows(BusinessException.class,()->service.create(invalid,manager)).status);
    }
    @Test void noDuplicateOrOverCapacity(){
        long id=open(2);service.register(id,team("Ace"),player("p1"));
        assertEquals(409,assertThrows(BusinessException.class,()->service.register(id,team("Other"),player("p1"))).status);
        assertEquals(409,assertThrows(BusinessException.class,()->service.register(id,team("ace"),player("p2"))).status);
        service.register(id,team("Smash"),player("p2"));
        assertEquals(409,assertThrows(BusinessException.class,()->service.register(id,team("Third"),player("p3"))).status);
        assertEquals(2,registrations.countByTournament_Id(id));
    }
    @Test void concurrentRegistrationsCannotExceedCapacity()throws Exception{
        long id=open(2);service.register(id,team("First"),player("p1"));
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);
        try{
            Callable<Integer> a=()->{start.await();try{service.register(id,team("Second"),player("p2"));return 201;}catch(BusinessException e){return e.status;}};
            Callable<Integer> b=()->{start.await();try{service.register(id,team("Third"),player("p3"));return 201;}catch(BusinessException e){return e.status;}};
            Future<Integer> f1=pool.submit(a),f2=pool.submit(b);start.countDown();
            assertEquals(Set.of(201,409),Set.of(f1.get(20,TimeUnit.SECONDS),f2.get(20,TimeUnit.SECONDS)));
            assertEquals(2,registrations.countByTournament_Id(id));
        }finally{pool.shutdownNow();}
    }
    @Test void cancelRetainsRegistrationAndHidesCatalog(){
        long id=open(8);service.register(id,team("Ace"),player("p1"));service.delete(id,manager);
        assertEquals(Status.ANNULE,tournaments.findById(id).orElseThrow().status);
        assertEquals(1,registrations.countByTournament_Id(id));
        assertTrue(service.list(player("p2")).isEmpty());
        assertEquals(Status.ANNULE,service.mine(player("p1")).get(0).status());
        assertEquals(409,assertThrows(BusinessException.class,()->service.register(id,team("Other"),player("p2"))).status);
    }
    @Test void closedTournamentAndWithdrawal(){
        long id=open(8);service.register(id,team("Ace"),player("p1"));service.withdraw(id,player("p1"));
        assertEquals(0,registrations.countByTournament_Id(id));
        service.changeStatus(id,Status.FERME,manager);
        assertEquals(409,assertThrows(BusinessException.class,()->service.register(id,team("Ace"),player("p1"))).status);
    }
    @Test void scoreAndRankingFromRegisteredTeams(){
        long id=open(8);
        long a=service.register(id,team("Ace"),player("p1")).id();
        long b=service.register(id,team("Smash"),player("p2")).id();
        service.changeStatus(id,Status.FERME,manager);
        Tournament t=tournaments.findById(id).orElseThrow();t.startDate=TournamentService.today().minusDays(1);t.endDate=TournamentService.today().plusDays(1);tournaments.save(t);
        MatchView m=service.addMatch(id,new MatchInput(a,b,TournamentService.today().minusDays(1).atTime(10,0),"Poule A","Terrain 1"),manager);
        service.changeStatus(id,Status.EN_COURS,manager);
        assertEquals(400,assertThrows(BusinessException.class,()->service.score(id,m.id(),new ScoreInput(1,1),manager)).status);
        service.score(id,m.id(),new ScoreInput(2,1),manager);
        Detail detail=service.detail(id,player("p1"));
        assertEquals(3,detail.ranking().get(0).points());assertEquals("Ace",detail.ranking().get(0).teamName());
        assertEquals(Status.TERMINE,service.changeStatus(id,Status.TERMINE,manager).status());
    }
    @Test void playerCannotRegisterWithoutAcceptance()throws Exception{
        long id=open(8);
        mvc.perform(post("/api/tournaments/{id}/registrations",id).with(httpBasic("joueur","demo1234"))
            .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(new RegistrationInput("Ace","Partner",Level.INTERMEDIAIRE,false))))
            .andExpect(status().isBadRequest());
    }
}
