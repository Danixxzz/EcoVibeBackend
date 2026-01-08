package com.clothingexchange.backend.controller;

import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true") // si connette al frontend e accetta i cookie


public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    // login
    // https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html
    // facciamo in modo che la sessione persista fra tutte le richieste, salvando username e role nella sessione
    // nelle richieste successive il browser invia JSessionid e recuperiamo username e role dalla sessione con session.getAttribute negli endpoint
    // infine al logout invalidiamo la sessione (cercando c'è un timer che una volta scaduto invalida la sessione automaticamente (20/30 min)
    //
    @PostMapping("/login")
    public ResponseEntity<?> login(HttpSession session, @RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Username e password sono obbligatori")
            );
        }

        final boolean success;
        try {
            success = authService.login(username, password);
        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Credenziali non valide")
            );
        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    Map.of("success", false, "message", "Errore durante il login")
            );
        }

        if (!success) {
            return ResponseEntity.status(401).body(
                    Map.of("success", false, "message", "Credenziali non valide")
            );
        }

        String existing = (String) session.getAttribute("username");
        if (existing != null && existing.equals(username)) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Utente già autenticato", "username", username));
        }

        session.setAttribute("username", username);
        String role = authService.getUserInfo(username).map(User::getRole).orElse("USER");
        session.setAttribute("role", role);

        var authorities = java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role));
        var authToken = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(username, null, authorities);
        var context = org.springframework.security.core.context.SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authToken);
        org.springframework.security.core.context.SecurityContextHolder.setContext(context);

        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return ResponseEntity.ok(Map.of("success", true, "message", "Login effettuato", "username", username));
    }


    //r9ceve username, password, ruolo e nome, risponde con successo o fallimento
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String role = body.getOrDefault("role", "USER");
        String displayName = body.getOrDefault("displayName", username);

        boolean success = authService.register(username, password, role, displayName);
        if (success) {
            return ResponseEntity.ok(Map.of("success", true, "message", "User registrato"));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "User già esistente"));
        }
    }

    // logout, invalidiamo la sessione
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        String existing = (String) session.getAttribute("username");
        if (existing == null) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Nessun utente loggato"));
        }
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logout effettuato"));
    }

    // restituisce le infomazioni di uno user specifico, se non esiste restituisce 404
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getUserInfo(@PathVariable String username) {
        Optional<User> userOpt = authService.getUserInfo(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return ResponseEntity.ok(Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "role", user.getRole(),
                    "displayName", user.getDisplayName()
            ));
        }
        return ResponseEntity.notFound().build();
    }

    // per verificare lo stato della sessione
    // provare che tutto stia funzionando al meglio
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
        String role = (String) session.getAttribute("role");
        return ResponseEntity.ok(Map.of("authenticated", true, "username", username, "role", role));
    }

}
