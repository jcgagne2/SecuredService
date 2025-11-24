package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "acl_class")
@Immutable
@Getter
public class AclClass {

    @Id
    private Long id;

    @Column(name = "class")
    private String className;
}
