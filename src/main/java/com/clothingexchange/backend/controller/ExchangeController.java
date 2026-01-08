package com.clothingexchange.backend.controller;

import com.clothingexchange.backend.model.Exchange;
import com.clothingexchange.backend.service.ClothingService;
import com.clothingexchange.backend.service.ExchangeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.clothingexchange.backend.model.Clothing;
import java.util.Optional;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exchanges")
@CrossOrigin(origins = "http://localhost:5173")
public class ExchangeController {

    private final ExchangeService exchangeService;
    private final ClothingService clothingService;

    @Autowired
    public ExchangeController(ExchangeService exchangeService, ClothingService clothingService) {
        this.exchangeService = exchangeService;
        this.clothingService = clothingService;
    }

    // proponi uno scambio, con le informazioni di chi e cosa
    // aggiunta sessione Http con controlli: se user è autenticato, se l'user è il proprietario del vestito allora può proporre scambio
    @PostMapping("/propose")
    public ResponseEntity<?> proposeExchange(HttpSession session,
                                             @RequestParam String toUser,
                                             @RequestParam Long offeredClothingId,
                                             @RequestParam Long requestedClothingId) {
        String fromUser = (String) session.getAttribute("username");
        if (fromUser == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        Optional<Clothing> offeredClothing = clothingService.getClothingById(offeredClothingId);
        if (offeredClothing.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vestito offerto non trovato"));
        }

        String offeredOwner = offeredClothing.get().getOwner().getUsername();
        if (!fromUser.equals(offeredOwner)) {
            return ResponseEntity.status(403).body(Map.of("message", "Non puoi offrire vestiti che non possiedi"));
        }

        try {
            Exchange exchange = exchangeService.proposeExchange(fromUser, toUser, offeredClothingId, requestedClothingId);
            return ResponseEntity.ok(exchange);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // accetta scambio
    // aggiunta
    @PostMapping("/{id}/accept")
    public ResponseEntity<?> acceptExchange(@PathVariable Long id, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        try {
            Exchange exchange = exchangeService.getExchangeById(id);

            if (!exchange.getToUser().getUsername().equals(loggedUsername)) {
                return ResponseEntity.status(403).body(Map.of("message", "Non puoi accettare questo scambio"));
            }

            Exchange accepted = exchangeService.acceptExchange(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Exchange accepted", "exchange", accepted));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    //rifiuta scambio
    // aggiunta sessione Http che controlla che l'user sia autenticato e controlla che l'user che ha ricevuto lo scambio sia colui che sta cercando di rifiutare
    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectExchange(@PathVariable Long id, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        try {
            Exchange exchange = exchangeService.getExchangeById(id);

            if (!exchange.getToUser().getUsername().equals(loggedUsername)) {
                return ResponseEntity.status(403).body(Map.of("message", "Non puoi rifiutare questo scambio"));
            }

            Exchange rejected = exchangeService.rejectExchange(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Exchange rejected", "exchange", rejected));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // returna tutti gli scambi (in generale)
    // aggiunta Http session per verificare che l'utente sia loggato (in realtà non è necessario)
    @GetMapping
    public ResponseEntity<?> getAllExchanges(HttpSession session) {

        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }

        List<Exchange> exchanges = exchangeService.getAllExchanges();
        return ResponseEntity.ok(exchanges);
    }

    // returna i tuoi scambi
    // Http session aggiunta, controlliamo che l'utente sia loggato e che l'utente che chiede di accedere agli scambi sia effettivametne l'owner
    @GetMapping("/mine/{username}")
    public ResponseEntity<?> myExchanges(@PathVariable String username, HttpSession session) {
        String loggedUsername = (String) session.getAttribute("username");
        if (loggedUsername == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        if (!loggedUsername.equals(username)) {
            return ResponseEntity.status(403).body(Map.of("message", "Accesso negato: non puoi visualizzare gli scambi di altri utenti"));
        }

        return ResponseEntity.ok(exchangeService.getExchangesForUser(loggedUsername));
    }

    // returna tutti gli scambi
    // Http session aggiunta, controlliamo che sia autentica e che l'utente autenticato sia l'admin
    @GetMapping("/history")
    public ResponseEntity<?> getExchangeHistory(HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");

        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("message", "Non ADMIN, accesso negato"));
        }

        return ResponseEntity.ok(exchangeService.getAllExchangeHistory());
    }

    // ripristina lo scambio (funzione dell'admin)
    // HTTP session aggiunta, controlliamo che sia autenticato e che abbia il ruolo ADMIN
    @PostMapping("/history/{id}/undo")
    public ResponseEntity<?> undoExchange(HttpSession session, @PathVariable Long id) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");

        if (username == null) {
            return ResponseEntity.status(401).body(Map.of("message", "Non autenticato"));
        }
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).body(Map.of("message", "Non ADMIN, accesso negato"));
        }

        try{
            exchangeService.undoExchange(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Scambio annullato con successo"));
        }catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }

    }

}
