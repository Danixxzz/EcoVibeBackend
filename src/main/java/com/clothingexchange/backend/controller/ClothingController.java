package com.clothingexchange.backend.controller;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.service.ClothingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clothing")
@CrossOrigin(origins = "http://localhost:5173")
public class ClothingController {

    private final ClothingService clothingService;

    @Autowired
    public ClothingController(ClothingService clothingService) {
        this.clothingService = clothingService;
    }


    // returna tutti i vestiti
    // controlliamo che l'utente sia loggato
    @GetMapping
    public ResponseEntity<?> getAllClothing(HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        return ResponseEntity.ok(clothingService.getAllClothing());
    }

    // returna i vestiti in base all'id
    // controlliamo che l'utente sia loggato
    @GetMapping("/{id}")
    public ResponseEntity<?> getClothingById(@PathVariable Long id, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        Optional<Clothing> clothing = clothingService.getClothingById(id);
        return clothing.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // crea un vestito
    // controlliamo solo che l'utente sia loggato, non c'è bisogno di verificare che sia l'owner perchè lo sta creando
    @PostMapping
    public ResponseEntity<?> createClothing(HttpSession session, @RequestBody Clothing clothing) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        try {
            Clothing saved = clothingService.createClothing(loggedUsername, clothing);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // aggiorna un vestito
    // qui invece controlliamo anche che sia l'owner perchè deve poter modificare solo un proprio vestito
    @PutMapping("/{id}")
    public ResponseEntity<?> updateClothing(@PathVariable Long id, @RequestBody Clothing updates, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        Optional<Clothing> existingClothing = clothingService.getClothingById(id);
        if (existingClothing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (!existingClothing.get().getOwner().getUsername().equals(username)) {
            return ResponseEntity.status(403).body(Map.of("message", "Non puoi modificare i vestiti di altri utenti"));
        }

        Optional<Clothing> updated = clothingService.updateClothing(id, updates);
        return updated.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // elimina un vestito
    // qui invece controlliamo anche che sia l'owner perchè deve poter eliminare solo un proprio vestito
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClothing(@PathVariable Long id, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        Optional<Clothing> clothing = clothingService.getClothingById(id);
        if (clothing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String ownerUsername = clothing.get().getOwner().getUsername();

        if (!loggedUsername.equals(ownerUsername)) {
            String role = (String) session.getAttribute("role");
            if (!"ADMIN".equals(role)) {
                return ResponseEntity.status(403).body(Map.of("message", "Non sei autorizzato ad eliminare questo vestito"));
            }
        }

        boolean deleted = clothingService.deleteClothing(id, loggedUsername);
        if (deleted) {
            return ResponseEntity.ok(Map.of("message", "Vestito eliminato"));
        }
        return ResponseEntity.status(403).body(Map.of("message", "Errore nell'eliminazione"));
    }


    // returna i vestiti in base all'username
    // controlliamo che sia loggato e che sia l'utente proprietario di quei vestiti
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getByUsername(@PathVariable String username, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");

        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        if (!loggedUsername.equals(username)) {
            return ResponseEntity.status(403).body(Map.of("message", "Accesso negato: non puoi visualizzare i vestiti di altri utenti"));
        }

        return ResponseEntity.ok(clothingService.getByUsername(username));
    }


    // aggiunge o rimuove un vestito dai preferiti
    // controlliamo che sia loggato e che sia l'owner che vuole mettere like al vestito(questo perchè in realtà non è il
    // preferito la funzione)
    @PostMapping("/{id}/favorite")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long id, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");

        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        Optional<Clothing> clothe = clothingService.getClothingById(id);
        if (clothe.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String ownerUsername = clothe.get().getOwner().getUsername();

        if (!loggedUsername.equals(ownerUsername)) {
                return ResponseEntity.status(403).body(Map.of("message", "Questo non è il tuo vestito"));
            }


        try {
            Clothing clothing = clothingService.toggleFavorite(id, loggedUsername);
            return ResponseEntity.ok(clothing);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }

    // returna i vestiti in base ai preferiti di un utente
    // controlliamo che sia loggato
    @GetMapping("/favorites")
    public ResponseEntity<List<Clothing>> getFavorites(HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");

        if (loggedUsername == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(clothingService.getFavorites(loggedUsername));
    }

    // aggiunge un like
    // controlliamo che sia loggato, visto che tutti possono mettere like
    @PostMapping("/{id}/like")
    public ResponseEntity<?> addLike(@PathVariable Long id, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        try {
            Clothing clothing = clothingService.addLike(id, username);
            return ResponseEntity.ok(clothing);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // returna i vestiti della community

    @GetMapping("/community")
    public ResponseEntity<?> getCommunityClothing(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        List<Clothing> allClothing = clothingService.getAllClothing();
        return ResponseEntity.ok(allClothing);
    }


    // aggiorna la posizione di tutti i vestiti
    @PutMapping("/positions")
    public ResponseEntity<?> updateMultiplePositions(@RequestBody List<Clothing> clothingList, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        return ResponseEntity.ok(clothingService.updateMultiplePositions(clothingList));
    }


}
