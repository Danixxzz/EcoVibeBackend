package com.clothingexchange.backend.config;

import com.clothingexchange.backend.model.Clothing;
import com.clothingexchange.backend.model.Exchange;
import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.repository.ClothingRepository;
import com.clothingexchange.backend.repository.ExchangeRepository;
import com.clothingexchange.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   ClothingRepository clothingRepository,
                                   ExchangeRepository exchangeRepository) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            // utenti pre caricati
            if (userRepository.count() == 0) {
                userRepository.save(new User("user1", encoder.encode("user1"), "USER", "User One"));
                userRepository.save(new User("user2", encoder.encode("user2"), "USER", "User Two"));
                userRepository.save(new User("admin", encoder.encode("admin"), "ADMIN", "Administrator"));
            }

            // vestiti precaricati
            if (clothingRepository.count() == 0) {
                User user1 = userRepository.findByUsername("user1").orElseThrow();
                User user2 = userRepository.findByUsername("user2").orElseThrow();


                Clothing c1 = new Clothing("Vestito Beige", "Vestito beige",
                        "https://images.unsplash.com/photo-1434389677669-e08b4cac3105?q=80&w=3220&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "Vestiti", user1);
                c1.setColumnId("wardrobe1");
                c1.setPositionInColumn(1);
                c1.setX(50);
                c1.setY(100);
                c1.setLikes(2);

                Clothing c2 = new Clothing("Maglietta azzurra", "Maglietta azzurra",
                        "https://images.unsplash.com/photo-1564584217132-2271feaeb3c5?q=80&w=2340&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "T-shirt", user2);
                c2.setColumnId("wardrobe1");
                c2.setPositionInColumn(2);
                c2.setX(80);
                c2.setY(150);
                c2.setLikes(5);

                Clothing c3 = new Clothing("Felpa bianca", "Felpa bianca",
                        "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?q=80&w=1972&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "Felpe", user1);
                c3.setColumnId("wardrobe2");
                c3.setPositionInColumn(1);
                c3.setX(120);
                c3.setY(220);
                c3.setLikes(3);

                Clothing c4 = new Clothing("Maglietta Bianca", "Maglietta Bianca",
                        "https://images.unsplash.com/photo-1529374255404-311a2a4f1fd9?q=80&w=2338&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "T-shirt", user2);
                c4.setColumnId("wardrobe2");
                c4.setPositionInColumn(2);
                c4.setX(140);
                c4.setY(250);
                c4.setLikes(7);

                Clothing c5 = new Clothing("Vestito Nero", "Vestito Nero",
                        "https://images.unsplash.com/photo-1519554318711-aaf73ece6ff9?q=80&w=2340&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "Vestito", user1);
                c5.setColumnId("wardrobe3");
                c5.setPositionInColumn(1);
                c5.setX(60);
                c5.setY(120);
                c5.setLikes(4);


                Clothing s1 = new Clothing("Giacca di Jeans", "Giacca di Jeans",
                        "https://images.unsplash.com/photo-1543076447-215ad9ba6923?q=80&w=1974&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "Giacche", user1);
                s1.setColumnId("showcase");
                s1.setPositionInColumn(1);
                s1.setLikes(10);

                Clothing s2 = new Clothing("Camicia a righe", "Camicia a righe",
                        "https://images.unsplash.com/flagged/photo-1564468781192-f023d514222d?q=80&w=2340&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "Camicia", user2);
                s2.setColumnId("showcase");
                s2.setPositionInColumn(2);
                s2.setLikes(8);

                Clothing s3 = new Clothing("Maglietta bianca", "Maglietta Bianca",
                        "https://images.unsplash.com/photo-1651761179569-4ba2aa054997?q=80&w=2340&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D", "T-shirt", user1);
                s3.setColumnId("showcase");
                s3.setPositionInColumn(3);
                s3.setLikes(12);

                clothingRepository.save(c1);
                clothingRepository.save(c2);
                clothingRepository.save(c3);
                clothingRepository.save(c4);
                clothingRepository.save(c5);
                clothingRepository.save(s1);
                clothingRepository.save(s2);
                clothingRepository.save(s3);

                // scambi pre caricati


                if (exchangeRepository.count() == 0) {
                    Exchange ex1 = new Exchange(user1, user2, c1, c2);
                    Exchange ex2 = new Exchange(user2, user1, c3, c4);
                    Exchange ex3 = new Exchange(user1, user2, c5, c2);

                    exchangeRepository.save(ex1);
                    exchangeRepository.save(ex2);
                    exchangeRepository.save(ex3);
                }
            }
        };
    }
}
