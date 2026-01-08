package com.clothingexchange.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "likes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "clothing_id"})
})
public class Like {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "clothing_id", nullable = false)
    private Clothing clothing;

    public Like() {}

    public Like(User user, Clothing clothing) {
        this.user = user;
        this.clothing = clothing;
    }

    // Getter e setter
    public Long getId() { return id; }
    public User getUser() { return user; }
    public Clothing getClothing() { return clothing; }
}
