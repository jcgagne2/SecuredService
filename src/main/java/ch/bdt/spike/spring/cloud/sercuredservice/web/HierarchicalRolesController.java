package ch.bdt.spike.spring.cloud.sercuredservice.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/roles")
@Slf4j
public class HierarchicalRolesController {
    @GetMapping("/adminOnly")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> adminOnly(@AuthenticationPrincipal UserDetails user) {
        return getUser(user);
    }

    @GetMapping("/userOnly")
    @PreAuthorize("hasRole('USER')")
    public Map<String, Object> userOnly(@AuthenticationPrincipal UserDetails user) {
        return getUser(user);
    }

    @GetMapping("/guestOnly")
    @PreAuthorize("hasRole('GUEST')")
    public Map<String, Object> guestOnly(@AuthenticationPrincipal UserDetails user) {
        return getUser(user);
    }

    private static Map<String, Object> getUser(UserDetails user) {
        log.info("User: {}", user);
        return Map.of(
                "username", user.getUsername(),
                "authorities", user.getAuthorities()
        );
    }

}
