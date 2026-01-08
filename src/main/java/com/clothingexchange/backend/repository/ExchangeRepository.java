package com.clothingexchange.backend.repository;

import com.clothingexchange.backend.model.Exchange;
import com.clothingexchange.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangeRepository extends JpaRepository<Exchange, Long> {
    List<Exchange> findByFromUser(User fromUser);
    List<Exchange> findByToUser(User toUser);
    List<Exchange> findByFromUserUsernameOrToUserUsername(String fromUser, String toUser);



}
