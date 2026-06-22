package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import ch.bdt.spike.spring.cloud.sercuredservice.core.service.IRightsService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
@Profile("jwt")
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final IRightsService rightsService;

    /**
     * Un matcher pour la page de login.
     */
    private RequestMatcher loginMatcher = PathPatternRequestMatcher.withDefaults().matcher("/api/auth/login");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // On laisse passer la page de login
        return loginMatcher.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // On vérifie le header 'Authorization'
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            // Le préfixe 'Bearer' indique que c'est un token JWT
            // On récupère le token
            String token = header.substring(7);
            try {
                // Parsing du token
                Claims claims = jwtUtil.parseToken(token).getPayload();
                // Extraction de l'ID de l'utilisateur
                String userId = claims.getSubject();
                // Extraction des rôles
                List<String> roles = claims.get("roles", List.class);
                // Conversion des rôles en authorities
                List<? extends GrantedAuthority> authorities = roles.stream().map(SimpleGrantedAuthority::new).toList();

                User vUser = new User(userId, "", authorities);
                Authentication auth = new UsernamePasswordAuthenticationToken(vUser, "", authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
                //request.setAttribute("userRights", rights);
            } catch (Exception e) {
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
