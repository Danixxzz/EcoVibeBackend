package com.clothingexchange.backend.repository;

import com.clothingexchange.backend.model.Like;
import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.model.Clothing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByUserAndClothing(User user, Clothing clothing);
    boolean existsByUserAndClothing(User user, Clothing clothing);
}
