package com.clothingexchange.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "exchange_history")
public class ExchangeHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;

    @ManyToOne
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;

    @ManyToOne
    @JoinColumn(name = "offered_clothing_id", nullable = false)
    private Clothing offeredClothing;

    @ManyToOne
    @JoinColumn(name = "requested_clothing_id", nullable = false)
    private Clothing requestedClothing;

    @Column(nullable = false)
    private LocalDateTime exchangeDate;

    @Column
    private LocalDateTime undoDate;

    @Column(nullable = false)
    private String status = "COMPLETATO"; // lo stato può essere completato o annullato

    public ExchangeHistory() {}

    public ExchangeHistory(User fromUser, User toUser, Clothing offeredClothing, Clothing requestedClothing) {
        this.fromUser = fromUser;
        this.toUser = toUser;
        this.offeredClothing = offeredClothing;
        this.requestedClothing = requestedClothing;
        this.exchangeDate = LocalDateTime.now();
    }

    // getter e setter
    public LocalDateTime getUndoDate() {return undoDate;}
    public void setUndoDate(LocalDateTime undoDate) {this.undoDate = undoDate;}
    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}
    public Long getId() {return id;}
    public User getFromUser() {return fromUser;}
    public User getToUser() {return toUser;}
    public Clothing getOfferedClothing() {return offeredClothing;}
    public Clothing getRequestedClothing() {return requestedClothing;}
    public LocalDateTime getExchangeDate() {return exchangeDate;}
    public void setExchangeDate(LocalDateTime exchangeDate) {this.exchangeDate = exchangeDate;}
}
