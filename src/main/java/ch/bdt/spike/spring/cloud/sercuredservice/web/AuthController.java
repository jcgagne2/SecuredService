package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.security.JwtUtil;
import ch.bdt.spike.spring.cloud.sercuredservice.core.service.RightsService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final RightsService rightsService;

    public AuthController(JwtUtil jwtUtil, RightsService rightsService) {
        this.jwtUtil = jwtUtil;
        this.rightsService = rightsService;
    }

    record LoginRequest(String userId, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Validated LoginRequest body) {
        if (body.userId() == null || body.userId().isBlank()) {
            return ResponseEntity.badRequest().body("missing userId");
        }

        var rights = rightsService.getRightsForUser(body.userId());

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", rights);

        String token = jwtUtil.generateToken(body.userId(), claims);

        return ResponseEntity.ok(Map.of("token", token));
    }
}
