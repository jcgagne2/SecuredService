package ch.bdt.spike.spring.cloud.sercuredservice.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.hierarchicalroles.NullRoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Slf4j
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {


    @Bean
    @Profile("default")
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security filter chain, profile default");
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize.requestMatchers("/actuator/**").permitAll()
                                                         .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults())
        //.formLogin(Customizer.withDefaults())
        ;

        return http.build();
    }

    @Bean
    @Profile("default")
    InMemoryUserDetailsManager inMemoryUserDetailsManager() {
        return new InMemoryUserDetailsManager(createUser("admin", "ADMIN", "SYSTEM"),
                                              createUser("tutu", "USER"),
                                              createUser("gaga", "GUEST"));
    }

    @Bean
    static RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
                                .role("ADMIN").implies("USER")
                                .role("USER").implies("GUEST")
                                .build();
        //return new NullRoleHierarchy();
    }

    @Bean
    DefaultAuthenticationEventPublisher defaultAuthenticationEventPublisher(ApplicationEventPublisher delegate) {
        return new DefaultAuthenticationEventPublisher(delegate);
    }


    private static UserDetails createUser(String username, String... roles) {
        return User.withDefaultPasswordEncoder()
                   .username(username)
                   .password("x")
                   .roles(roles)
                   .build();
    }


}
