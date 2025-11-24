package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.util.List;

@Entity
@Table(name = "acl_object_identity")
@Immutable
@Getter
public class AclObjectIdentity {

    @Id
    private Long id;

    @Column(name = "object_id_identity")
    private Long objectIdIdentity;

    @ManyToOne
    @JoinColumn(name = "object_id_class")
    private AclClass aclClass;

    @OneToMany(mappedBy = "aclObjectIdentity")
    private List<AclEntry> entries;
}
