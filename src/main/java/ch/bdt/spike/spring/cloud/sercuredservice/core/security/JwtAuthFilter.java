package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import ch.bdt.spike.spring.cloud.sercuredservice.core.service.RightsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RightsService rightsService;

    private final RequestMatcher loginMatcher = PathPatternRequestMatcher.withDefaults().matcher("/api/auth/login");

    public JwtAuthFilter(JwtUtil jwtUtil, RightsService rightsService) {
        this.jwtUtil = jwtUtil;
        this.rightsService = rightsService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return loginMatcher.matches(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                var claimsJws = jwtUtil.parseToken(token);
                String userId = claimsJws.getBody().getSubject();

                var rights = rightsService.getRightsForUser(userId);

                var auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(auth);
                request.setAttribute("userRights", rights);

            } catch (Exception e) {
                e.printStackTrace();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
