package ch.bdt.spike.spring.cloud.sercuredservice.web;

import ch.bdt.spike.spring.cloud.sercuredservice.core.security.JwtUtil;
import ch.bdt.spike.spring.cloud.sercuredservice.core.service.IRightsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Profile("jwt")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;

    private final IRightsService rightsService;

    public record LoginRequest(String userId, String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Validated LoginRequest body) {
        if (body.userId() == null || body.userId().isBlank()) {
            return ResponseEntity.badRequest().body("missing userId");
        }

        // Chargement des droits pour ce user
        //List<String> rights = rightsService.getRightsForUser(body.userId());
        //
        //// Stockage dans les claims
        //Map<String, Object> claims = new HashMap<>();
        //claims.put("roles", rights);

        // Création du token
        String token = jwtUtil.generateToken(body.userId(), new HashMap<>());

        return ResponseEntity.ok(Map.of("token", token));
    }
}
