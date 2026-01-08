package com.clothingexchange.backend.service;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.model.Exchange;
import com.clothingexchange.backend.model.ExchangeHistory;
import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.repository.ClothingRepository;
import com.clothingexchange.backend.repository.ExchangeHistoryRepository;
import com.clothingexchange.backend.repository.ExchangeRepository;
import com.clothingexchange.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

import java.util.List;

@Service
public class ExchangeService {

    private final ExchangeRepository exchangeRepository;
    private final ClothingRepository clothingRepository;
    private final UserRepository userRepository;
    private final ExchangeHistoryRepository exchangeHistoryRepository;

    //costruttore
    @Autowired
    public ExchangeService(ExchangeRepository exchangeRepository,
                           ClothingRepository clothingRepository,
                           UserRepository userRepository, ExchangeHistoryRepository exchangeHistoryRepository) {
        this.exchangeRepository = exchangeRepository;
        this.clothingRepository = clothingRepository;
        this.userRepository = userRepository;
        this.exchangeHistoryRepository = exchangeHistoryRepository;
    }

    // proponi uno scambio
    public Exchange proposeExchange(String fromUser, String toUser, Long offeredClothingId, Long requestedClothingId) {
        User from = userRepository.findByUsername(fromUser)
                .orElseThrow(() -> new RuntimeException("Utente non trovato: " + fromUser));
        User to = userRepository.findByUsername(toUser)
                .orElseThrow(() -> new RuntimeException("Utente non trovato: " + toUser));

        Clothing offered = clothingRepository.findById(offeredClothingId)
                .orElseThrow(() -> new RuntimeException("Vestito non trovato: " + offeredClothingId));
        Clothing requested = clothingRepository.findById(requestedClothingId)
                .orElseThrow(() -> new RuntimeException("Vestito non trovato: " + requestedClothingId));

        Exchange exchange = new Exchange(from, to, offered, requested);
        return exchangeRepository.save(exchange);
    }

    // accetta scambio
    public Exchange acceptExchange(Long id) {
        Exchange exchange = exchangeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scambio non trovato: " + id));


        Clothing offered = exchange.getOfferedClothing();
        Clothing requested = exchange.getRequestedClothing();

        User fromUser = exchange.getFromUser();
        User toUser = exchange.getToUser();

        // scambia il proprietario
        offered.setOwner(toUser);
        requested.setOwner(fromUser);

        clothingRepository.save(offered);
        clothingRepository.save(requested);

        // non eliminiamo più ma salviamo lo scambio nella History
        //

        ExchangeHistory history = new ExchangeHistory(fromUser, toUser, offered, requested);
        exchangeHistoryRepository.save(history);

        exchangeRepository.deleteById(id);

        return exchange;
    }

    // rifiuta scambio
    public Exchange rejectExchange(Long id) {
        Exchange exchange = exchangeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scambio non trovato: " + id));

        // semplicemente eliminiao lo scambio senza che avvenga effettivamente
        exchangeRepository.deleteById(id);

        return exchange;
    }

    // mostra gli scambi in base all'utente
    public List<Exchange> getExchangesForUser(String username) {
        return exchangeRepository.findByFromUserUsernameOrToUserUsername(username, username);
    }

    // mostra tutti gli scambi
    public List<Exchange> getAllExchanges() {
        return exchangeRepository.findAll();
    }

    // ottieni gli scambi in base all'id
    public Exchange getExchangeById(Long id) {
        return exchangeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scambio non trovato: " + id));
    }

    public List<ExchangeHistory> getAllExchangeHistory() {
        return exchangeHistoryRepository.findAll();
    }

    public void undoExchange(Long historyId) {
        ExchangeHistory history = exchangeHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("Scambio nello storico non trovato: " + historyId));

        if ("ANNULLATO".equals(history.getStatus())) {
            throw new RuntimeException("Scambio già annullato");
        }

        Clothing offered = history.getOfferedClothing();
        Clothing requested = history.getRequestedClothing();

        User fromOriginalUser = history.getFromUser();
        User toOriginalUser = history.getToUser();

        offered.setOwner(fromOriginalUser);
        requested.setOwner(toOriginalUser);

        clothingRepository.save(offered);
        clothingRepository.save(requested);

        history.setStatus("ANNULLATO");
        history.setUndoDate(LocalDateTime.now());
        exchangeHistoryRepository.save(history);
    }
}
