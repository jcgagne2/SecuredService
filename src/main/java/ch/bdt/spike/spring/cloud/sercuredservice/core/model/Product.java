package ch.bdt.spike.spring.cloud.sercuredservice.core.model;

import ch.bdt.spike.spring.cloud.sercuredservice.core.security.HintAwareDeniedHandler;
import ch.bdt.spike.spring.cloud.sercuredservice.core.security.MyHint;
import ch.bdt.spike.spring.cloud.sercuredservice.core.security.NullWhenDeniedHandler;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authorization.method.HandleAuthorizationDenied;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private String name;

    private double price;

    private String description;

    @Enumerated(EnumType.STRING)
    private Category category;

    @PostAuthorize("hasRole('ADMIN')")
    @HandleAuthorizationDenied(handlerClass = HintAwareDeniedHandler.class)
    @MyHint("§")
    public String getDescription() {
        return description;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @HandleAuthorizationDenied(handlerClass = NullWhenDeniedHandler.class)
    public Category getCategory() {
        return category;
    }

    public boolean isMadeInChina() {
        return category.isMadeInChina();
    }

}