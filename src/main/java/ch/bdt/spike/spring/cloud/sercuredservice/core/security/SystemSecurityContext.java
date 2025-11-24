package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class SystemSecurityContext {

    private static final Authentication SYSTEM_AUTH =
            UsernamePasswordAuthenticationToken.authenticated(
                    "system",
                    "N/A",
                    AuthorityUtils.createAuthorityList("ROLE_SYSTEM")
            );

    public <T> T runAsSystem(Supplier<T> action) {
        SecurityContext old = SecurityContextHolder.getContext();
        try {
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(SYSTEM_AUTH);
            SecurityContextHolder.setContext(context);
            return action.get();
        } finally {
            SecurityContextHolder.setContext(old);
        }
    }

    public void runAsSystem(Runnable action) {
        runAsSystem(() -> {
            action.run();
            return null;
        });
    }
}
