package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "acl_entry")
@Immutable
@Getter
public class AclEntry {

    @Id
    private Long id;

    @Column(name = "ace_order")
    private Integer aceOrder;

    private Integer mask;

    private boolean granting;

    @ManyToOne
    @JoinColumn(name = "sid")
    private AclSid sid;

    @ManyToOne
    @JoinColumn(name = "acl_object_identity")
    private AclObjectIdentity aclObjectIdentity;
}
