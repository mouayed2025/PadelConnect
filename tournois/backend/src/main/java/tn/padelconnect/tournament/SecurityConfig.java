package tn.padelconnect.tournament;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private HttpSecurity common(HttpSecurity http) throws Exception {
        return http.csrf(c->c.disable())
            .sessionManagement(c->c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a->a
                .requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/api/health").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET,"/api/tournaments","/api/tournaments/{id}").permitAll()
                .anyRequest().authenticated());
    }

    @Bean @Profile("demo")
    SecurityFilterChain demo(HttpSecurity http)throws Exception{return common(http).httpBasic(Customizer.withDefaults()).build();}
    @Bean @Profile("demo") PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean @Profile("demo")
    UserDetailsService demoUsers(PasswordEncoder encoder){
        String password=encoder.encode("demo1234");
        return new InMemoryUserDetailsManager(
            User.withUsername("joueur").password(password).roles("JOUEUR").build(),
            User.withUsername("joueur2").password(password).roles("JOUEUR").build(),
            User.withUsername("gerant").password(password).roles("GERANT").build(),
            User.withUsername("autre-gerant").password(password).roles("GERANT").build());
    }

    @Bean @Profile("!demo")
    JwtDecoder decoder(@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer,
                       @Value("${app.jwt-audience}") String audience) {
        NimbusJwtDecoder decoder=JwtDecoders.fromIssuerLocation(issuer);
        OAuth2TokenValidator<Jwt> aud=jwt->jwt.getAudience().contains(audience)?OAuth2TokenValidatorResult.success():
            OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Audience incorrecte",null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(issuer),aud));
        return decoder;
    }
    @Bean @Profile("!demo")
    SecurityFilterChain oidc(HttpSecurity http)throws Exception{
        JwtAuthenticationConverter converter=new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt->{
            Object realm=jwt.getClaim("realm_access");
            if(realm instanceof Map<?,?> m && m.get("roles") instanceof Collection<?> roles)
                return roles.stream().map(String::valueOf).filter(Set.of("GERANT","JOUEUR","ADMIN","VISITEUR")::contains)
                    .<org.springframework.security.core.GrantedAuthority>map(r->new SimpleGrantedAuthority("ROLE_"+r)).toList();
            return List.of();
        });
        return common(http).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
    }
}
