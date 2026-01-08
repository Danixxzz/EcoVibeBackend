package com.clothingexchange.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clothing")
public class Clothing {

    //id generato dal db
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //campi principali
    @Column(nullable = false)
    private String title;

    private String description;

    private String imageUrl;

    private String category;

    // campi dnd
    private String columnId;
    private Integer x;
    private Integer y;
    private Integer positionInColumn;


    // ogni vestito ha un owner
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    //costruttori
    public Clothing() {}

    public Clothing(String title, String description, String imageUrl, String category, User owner) {
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.category = category;
        this.owner = owner;
    }

    //getter e setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) { this.id = id; }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) { this.title = title; }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) { this.category = category; }

    public String getColumnId() {
        return columnId;
    }

    public void setColumnId(String columnId) { this.columnId = columnId; }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) { this.x = x; }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) { this.y = y; }

    public Integer getPositionInColumn() {
        return positionInColumn;
    }

    public void setPositionInColumn(Integer positionInColumn) { this.positionInColumn = positionInColumn; }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) { this.owner = owner; }

    @Column(nullable = false)
    private int likes = 0;

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

}
