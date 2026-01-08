package com.clothingexchange.backend.service;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.model.Favorite;
import com.clothingexchange.backend.model.Like;
import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.repository.LikeRepository;
import com.clothingexchange.backend.repository.ClothingRepository;
import com.clothingexchange.backend.repository.FavoriteRepository;
import com.clothingexchange.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClothingService {

    private final ClothingRepository clothingRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final LikeRepository likeRepository;

    //costruttore
    @Autowired
    public ClothingService(ClothingRepository clothingRepository,
                           UserRepository userRepository,
                           FavoriteRepository favoriteRepository,
                           LikeRepository likeRepository) {
        this.clothingRepository = clothingRepository;
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.likeRepository = likeRepository;
    }

    //  ottieni tutti i vestiti
    public List<Clothing> getAllClothing() {
        return clothingRepository.findAll();
    }

    // ottieni i vestiti in base all'id
    public Optional<Clothing> getClothingById(Long id) {
        return clothingRepository.findById(id);
    }

    // crea un vestito
    public Clothing createClothing(String username, Clothing clothing) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
        clothing.setOwner(owner);
        return clothingRepository.save(clothing);
    }

    // aggiorna i vestiti
    public Optional<Clothing> updateClothing(Long id, Clothing updates) {
        return clothingRepository.findById(id).map(clothing -> {
            if (updates.getTitle() != null) clothing.setTitle(updates.getTitle());
            if (updates.getDescription() != null) clothing.setDescription(updates.getDescription());
            if (updates.getImageUrl() != null) clothing.setImageUrl(updates.getImageUrl());
            if (updates.getCategory() != null) clothing.setCategory(updates.getCategory());
            if (updates.getColumnId() != null) clothing.setColumnId(updates.getColumnId());
            if (updates.getX() != null) clothing.setX(updates.getX());
            if (updates.getY() != null) clothing.setY(updates.getY());
            if (updates.getPositionInColumn() != null) clothing.setPositionInColumn(updates.getPositionInColumn());
            return clothingRepository.save(clothing);
        });
    }

    // elimina vestiti
    public boolean deleteClothing(Long id, String username) {
        return clothingRepository.findById(id).map(clothing -> {
            if (clothing.getOwner().getUsername().equals(username) ||
                    clothing.getOwner().getRole().equals("ADMIN")) {
                clothingRepository.delete(clothing);
                return true;
            }
            return false;
        }).orElse(false);
    }

    // ottieni vestiti in base all'username
    public List<Clothing> getByUsername(String username) {
        User owner = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
        return clothingRepository.findByOwner(owner);
    }

    // recuperiamo utente e vestito, controlliamo se è già tra i preferiti e lo togliamo, altrimenti lo mettiamo tra i preferiti
    public Clothing toggleFavorite(Long clothingId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
        Clothing clothing = clothingRepository.findById(clothingId)
                .orElseThrow(() -> new RuntimeException("Vestito non trovato"));

        return favoriteRepository.findByUserAndClothing(user, clothing).map(fav -> {
            favoriteRepository.delete(fav);
            return clothing;
        }).orElseGet(() -> {
            favoriteRepository.save(new Favorite(user, clothing));
            return clothing;
        });
    }

    // ottieni i vestiti in base ai preferiti
    public List<Clothing> getFavorites(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
        return favoriteRepository.findByUser(user)
                .stream()
                .map(Favorite::getClothing)
                .toList();
    }


    // recuperiamo utente e vestito, controlliamo se è già presente il like e in caso lo togliamo, altrimenti lo mettiamo
    public Clothing addLike(Long clothingId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utente non trovato"));
        Clothing clothing = clothingRepository.findById(clothingId)
                .orElseThrow(() -> new RuntimeException("Vestito non trovato"));

        Optional<Like> existingLike = likeRepository.findByUserAndClothing(user, clothing);

        if (existingLike.isPresent()) {

            likeRepository.delete(existingLike.get());
            clothing.setLikes(Math.max(0, clothing.getLikes() - 1));
        } else {

            likeRepository.save(new Like(user, clothing));
            clothing.setLikes(clothing.getLikes() + 1);
        }

        return clothingRepository.save(clothing);
    }


    // aggiorna tutte le posizioni
    public List<Clothing> updateMultiplePositions(List<Clothing> clothingList) {
        return clothingRepository.saveAll(clothingList);
    }



}
