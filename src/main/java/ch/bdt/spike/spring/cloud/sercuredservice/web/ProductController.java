package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.ProductDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Product;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.authorization.method.AuthorizationAdvisor;
import org.springframework.security.authorization.method.AuthorizeReturnObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
@Slf4j
public class ProductController {
    @Resource
    private ProductDAO productDAO;

    @GetMapping("/allFiltered")
    @PostFilter("@madeInChinaForAdminOnly.decide(#root)")
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    @GetMapping("/allFromAcl")
    @PostFilter("hasPermission(filterObject, read)")
    public List<Product> getAllProductsSecured() {
        return productDAO.findAll();
    }

    @GetMapping("/count")
    public Long countProducts() {
        return productDAO.count();
    }

    @GetMapping("/get/{id}")
    @AuthorizeReturnObject
    public Product getProduct(@PathVariable Long id) {
        return productDAO.findById(id).orElse(null);
    }


    @GetMapping
    public ResponseEntity<?> getData(HttpServletRequest request) {
        // Récupération du userId injecté par le filtre JWT
        String userId = (String) request.getUserPrincipal().getName();
        //log.info("User ID: {}", userId);

        // Récupération des droits depuis l'attribut ajouté par JwtAuthFilter
        @SuppressWarnings("unchecked")
        List<String> rights = (List<String>) request.getAttribute("userRights");
        //log.info("Rights: {}", rights);

        if (rights == null) {
            return ResponseEntity.status(403).body(Map.of("error", "Aucun droit disponible"));
        }

        // Exemple de logique métier selon les droits
        Map<String, Object> response;
        if (rights.contains("WRITE")) {
            response = Map.of(
                    "user", userId,
                    "data", List.of("élément A", "élément B", "élément C"),
                    "info", "Données complètes visibles pour un utilisateur avec droit WRITE"
            );
        } else {
            response = Map.of(
                    "user", userId,
                    "data", List.of("élément A"),
                    "info", "Données restreintes visibles pour un utilisateur READ-only"
            );
        }

        return ResponseEntity.ok(response);
    }
}
