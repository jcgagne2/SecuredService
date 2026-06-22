package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.dao.ProductDAO;
import ch.bdt.spike.spring.cloud.sercuredservice.core.model.Product;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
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

    @GetMapping("/get/{id}")
    @PostAuthorize("hasPermission(returnObject, 'read')")
    @AuthorizeReturnObject
    public Product getProduct(@PathVariable Long id) {
        return productDAO.findById(id).orElse(null);
    }

    @GetMapping("/allFiltered")
    @PostFilter("@madeInChinaForAdminOnly.decide(#root)")
    @AuthorizeReturnObject
    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    @GetMapping("/allFromAcl")
    @PostFilter("hasPermission(filterObject, 'read')")
    @AuthorizeReturnObject
    public List<Product> getAllProductsSecured() {
        return productDAO.findAll();
    }

    @GetMapping("/count")
    public Long countProducts() {
        return productDAO.count();
    }

}
