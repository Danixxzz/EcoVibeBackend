package com.clothingexchange.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "favorites", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "clothing_id"})
})
public class Favorite {

    //id generato
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //un utente può avere molti preferiti
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "clothing_id", nullable = false)
    private Clothing clothing;

    //costruttori
    public Favorite() {}

    public Favorite(User user, Clothing clothing) {
        this.user = user;
        this.clothing = clothing;
    }

    //getter e setter
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Clothing getClothing() {
        return clothing;
    }

    public void setClothing(Clothing clothing) {
        this.clothing = clothing;
    }


}
