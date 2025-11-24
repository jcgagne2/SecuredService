package ch.bdt.spike.spring.cloud.sercuredservice.core.model.acl;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "acl_sid")
@Immutable
@Getter
public class AclSid {

    @Id
    private Long id;

    private boolean principal;

    private String sid;
}
