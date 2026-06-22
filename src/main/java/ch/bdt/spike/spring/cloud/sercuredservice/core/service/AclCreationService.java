package ch.bdt.spike.spring.cloud.sercuredservice.core.service;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Product;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.Directory;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.fs.File;
import ch.bdt.spike.spring.cloud.sercuredservice.core.security.SystemSecurityContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.domain.GrantedAuthoritySid;
import org.springframework.security.acls.domain.ObjectIdentityImpl;
import org.springframework.security.acls.model.MutableAcl;
import org.springframework.security.acls.model.MutableAclService;
import org.springframework.security.acls.model.ObjectIdentity;
import org.springframework.security.acls.model.Sid;
import org.springframework.stereotype.Service;

import java.io.Serializable;

@Service
public class AclCreationService {

    private final MutableAclService aclService;
    private final SystemSecurityContext systemSecurityContext;

    private final Sid systemSid = new GrantedAuthoritySid("ROLE_SYSTEM");

    public AclCreationService(MutableAclService aclService, SystemSecurityContext systemSecurityContext) {
        this.aclService = aclService;
        this.systemSecurityContext = systemSecurityContext;
    }

    @Transactional
    public void createAclFor(final Product aProduct, String aGrantedRole) {
        Sid vGrantedSid = new GrantedAuthoritySid(aGrantedRole);
        systemSecurityContext.runAsSystem(() -> {
            Serializable vIdentifier = aProduct.getId();
            ObjectIdentity oi = new ObjectIdentityImpl(Product.class, vIdentifier);

            MutableAcl acl = aclService.createAcl(oi);

            // Définir "ROLE_SYSTEM" comme propriétaire
            acl.setOwner(systemSid);

            // Exemple : ajouter une permission
            int vId = Integer.parseInt(vIdentifier.toString());
            // Une permission read
            acl.insertAce(acl.getEntries().size(), BasePermission.READ, vGrantedSid, true);
            aclService.updateAcl(acl);
        });
    }

    @Transactional
    public void createAclFor(final Directory aDirectory, String aGrantedRole) {
        systemSecurityContext.runAsSystem(() -> {
            Long vIdentifier = aDirectory.getId();
            ObjectIdentity oi = new ObjectIdentityImpl(Directory.class, vIdentifier);

            MutableAcl acl = aclService.createAcl(oi);
            // Définir "ROLE_SYSTEM" comme propriétaire
            acl.setOwner(systemSid);

            // Gestion de l'héritage des droits
            acl.setEntriesInheriting(true);
            if (aDirectory.getParent() != null) {
                // On branche sur le parent
                ObjectIdentity vParentOid = new ObjectIdentityImpl(Directory.class, aDirectory.getParent().getId());
                acl.setParent(aclService.readAclById(vParentOid));
            }
            if (aGrantedRole != null) {
                // On ajoute une permission READ à ce rôle
                var vGrantedSid = new GrantedAuthoritySid(aGrantedRole);
                acl.insertAce(acl.getEntries().size(), BasePermission.READ, vGrantedSid, true);
                acl.insertAce(acl.getEntries().size(), BasePermission.WRITE, vGrantedSid, true);
            }
            aclService.updateAcl(acl);
        });
    }

    @Transactional
    public void createAclFor(final File aFile) {
        systemSecurityContext.runAsSystem(() -> {
            Long vIdentifier = aFile.getId();
            ObjectIdentity oi = new ObjectIdentityImpl(File.class, vIdentifier);

            MutableAcl acl = aclService.createAcl(oi);
            // Définir "ROLE_SYSTEM" comme propriétaire
            acl.setOwner(systemSid);

            // Gestion de l'héritage des droits
            acl.setEntriesInheriting(true);
            ObjectIdentity vParentOid = new ObjectIdentityImpl(Directory.class, aFile.getParent().getId());
            acl.setParent(aclService.readAclById(vParentOid));

            aclService.updateAcl(acl);
        });
    }

}
