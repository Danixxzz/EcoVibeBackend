package com.clothingexchange.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "exchanges")
public class Exchange {

    // id generato dal db
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // molti scambi possono appartenere allo stesso utente
    @ManyToOne @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;

    @ManyToOne @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;

    @ManyToOne @JoinColumn(name = "offered_clothing_id", nullable = false)
    private Clothing offeredClothing;

    @ManyToOne @JoinColumn(name = "requested_clothing_id", nullable = false)
    private Clothing requestedClothing;

    // non può essere nullo, può essere PENDING, ACCEPTED, REJECTED, inizialmente è PENDING
    @Column(nullable = false)
    private String status = "PENDING";

    //costruttori
    public Exchange() {}
    public Exchange(User fromUser, User toUser, Clothing offeredClothing, Clothing requestedClothing) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.offeredClothing = offeredClothing;
        this.requestedClothing = requestedClothing;
    }

    //getter e setter
    public Long getId() { return id; }
    public User getFromUser() { return fromUser; }
    public User getToUser() { return toUser; }
    public Clothing getOfferedClothing() { return offeredClothing; }
    public Clothing getRequestedClothing() { return requestedClothing; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
