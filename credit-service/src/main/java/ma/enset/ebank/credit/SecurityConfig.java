package ma.enset.ebank.credit;
 import java.util.*; import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter; import org.springframework.security.core.authority.SimpleGrantedAuthority;
 @Configuration public class SecurityConfig {
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
 var converter=new JwtAuthenticationConverter(); converter.setJwtGrantedAuthoritiesConverter(jwt->{
 var realm=jwt.getClaimAsMap("realm_access"); if(realm==null || !(realm.get("roles") instanceof Collection<?> roles)) return List.of();
 return roles.stream().<org.springframework.security.core.GrantedAuthority>map(x->new SimpleGrantedAuthority("ROLE_"+x)).toList();
 });
 return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll().requestMatchers("/mcp","/mcp/**").hasRole("BOT").requestMatchers("/api/advisor/**").hasRole("CONSEILLER").requestMatchers("/api/client/**").hasRole("CLIENT").anyRequest().denyAll()).oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 } }