package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.acls.AclPermissionEvaluator;
import org.springframework.security.acls.model.AclService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class HierarchyAwareAclPermissionEvaluator extends AclPermissionEvaluator {

    private final RoleHierarchy roleHierarchy;

    public HierarchyAwareAclPermissionEvaluator(AclService service, RoleHierarchy roleHierarchy) {
        super(service);
        this.roleHierarchy = roleHierarchy;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Object domainObject, Object permission) {
        // Expand authorities via role hierarchy
        Collection<? extends GrantedAuthority> expanded =
                roleHierarchy.getReachableGrantedAuthorities(authentication.getAuthorities());

        Authentication expandedAuth = new UsernamePasswordAuthenticationToken(
                authentication.getPrincipal(),
                authentication.getCredentials(),
                expanded
        );

        return super.hasPermission(expandedAuth, domainObject, permission);
    }
}
