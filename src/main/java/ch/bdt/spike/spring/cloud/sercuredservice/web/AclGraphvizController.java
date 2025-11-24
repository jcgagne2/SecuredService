package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.service.AclGraphvizService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/security")
public class AclGraphvizController {

    private final AclGraphvizService service;

    public AclGraphvizController(AclGraphvizService service) {
        this.service = service;
    }

    @GetMapping(value = "/graph.svg", produces = "image/svg+xml")
    public ResponseEntity<String> svg() throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "image/svg+xml")
                .body(service.generateSvg());
    }

    @GetMapping(value = "/graph.dot", produces = "text/plain")
    public String dot() {
        return service.generateDot();
    }
}
