package ch.bdt.spike.spring.cloud.sercuredservice.core.security;

import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.stereotype.Component;

@Component("madeInChinaForAdminOnly")
@Slf4j
public class MadeInChinaForAdminOnlyRule {
    public boolean decide(MethodSecurityExpressionOperations operations) {
        // admin voit tout
        if (operations.hasRole("ADMIN")) {
            return true;
        }
        // Les autres ne voient pas les madeInChine
        Product product = (Product) operations.getFilterObject();
        boolean vAccepted = !product.getCategory().isMadeInChina();
        return vAccepted;
    }
}
