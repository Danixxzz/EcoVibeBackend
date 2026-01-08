package com.clothingexchange.backend.repository;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.clothingexchange.backend.model.Favorite;
import com.clothingexchange.backend.repository.FavoriteRepository;


import java.util.List;

@Repository
public interface ClothingRepository extends JpaRepository<Clothing, Long> {
    List<Clothing> findByCategory(String category);
    List<Clothing> findByOwner(User owner);
    List<Clothing> findByColumnId(String columnId);
}



