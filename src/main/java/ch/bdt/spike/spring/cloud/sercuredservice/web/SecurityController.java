package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.AclDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/security")
@Slf4j
public class SecurityController {
    @Resource
    private AclDAO aclDAO;

    @Resource
    private RoleHierarchy roleHierarchy;

    @GetMapping("/who")
    public Map<String, Object> whoAmI(@AuthenticationPrincipal UserDetails user) {
        log.info("User: {}", user);
        Collection<? extends GrantedAuthority> expanded = getReachableGrantedAuthorities(user);
        return Map.of("username",
                      user.getUsername(),
                      "authorities",
                      user.getAuthorities(),
                      "expandedAuthorities",
                      expanded);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/whos")
    public Map<String, Object> whoAmISecured(@AuthenticationPrincipal UserDetails user) {
        log.info("User: {}", user);
        Collection<? extends GrantedAuthority> expanded = getReachableGrantedAuthorities(user);
        return Map.of("username", user.getUsername(), "authorities", user.getAuthorities(),
                      "expandedAuthorities",
                      expanded);
    }


    @GetMapping("/acl")
    public ResponseEntity<?> getAuthorizedObjectIds(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aclDAO.findAuthorizedObjectIds(user.getUsername(),
                                                                getReachableGrantedAuthorityNames(user),
                                                                BasePermission.READ.getMask()));
    }

    @GetMapping("/aclx")
    public ResponseEntity<?> getAuthorizedObjectIdsAndClassName(@AuthenticationPrincipal UserDetails user) {
        List<Object> vMaps = aclDAO.findAuthorizedObjectIdsAndClassName(user.getUsername(),
                                                                        getReachableGrantedAuthorityNames(user),
                                                                        BasePermission.READ.getMask());
        log.info(vMaps.toString());
        return ResponseEntity.ok(vMaps);
    }

    @GetMapping("/aclh")
    public ResponseEntity<?> getAuthorizedObjectIdsRecursive(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aclDAO.findAuthorizedObjectIdsRecursive(user.getUsername(),
                                                                         getReachableGrantedAuthorityNames(user),
                                                                         BasePermission.READ.getMask()));
    }

    @GetMapping("/aclhx")
    public ResponseEntity<?> getAuthorizedObjectIdsAndClassNameRecursive(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aclDAO.findAuthorizedObjectIdsAndClassNameRecursive(user.getUsername(),
                                                                                     getReachableGrantedAuthorityNames(
                                                                                             user),
                                                                                     BasePermission.READ.getMask()));
    }

    @GetMapping("/aclh/dir")
    public ResponseEntity<?> getAuthorizedObjectIdsRecursiveDir(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aclDAO.findAuthorizedObjectIdsRecursiveForType(user.getUsername(),
                                                                                getReachableGrantedAuthorityNames(user),
                                                                                BasePermission.READ.getMask(),
                                                                                Directory.class.getName()));
    }

    @GetMapping("/aclh/file")
    public ResponseEntity<?> getAuthorizedObjectIdsRecursiveFile(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(aclDAO.findAuthorizedObjectIdsRecursiveForType(user.getUsername(),
                                                                                getReachableGrantedAuthorityNames(user),
                                                                                BasePermission.READ.getMask(),
                                                                                File.class.getName()));
    }

    private Collection<? extends GrantedAuthority> getReachableGrantedAuthorities(UserDetails user) {
        Collection<? extends GrantedAuthority> expanded =
                roleHierarchy.getReachableGrantedAuthorities(user.getAuthorities());
        return expanded;
    }

    private Collection<String> getReachableGrantedAuthorityNames(UserDetails user) {
        return getReachableGrantedAuthorities(user)
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }


}
