package com.clothingexchange.backend.repository;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.model.Favorite;
import com.clothingexchange.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndClothing(User user, Clothing clothing);
    long countByUser(User user);
}
