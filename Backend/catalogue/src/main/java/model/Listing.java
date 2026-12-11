package model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "listings")
public class Listing {

    @Id
    private String id;

    private ListingType type;
    private String title;
    private String description;
    private String categoryId;
    private String ownerId;
    private Integer priceCredits = 0;
    private String filiere;
    private String niveau;
    private ListingStatus status = ListingStatus.AVAILABLE;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Listing() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public ListingType getType() { return type; }
    public void setType(ListingType type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public Integer getPriceCredits() { return priceCredits; }
    public void setPriceCredits(Integer priceCredits) { this.priceCredits = priceCredits; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public ListingStatus getStatus() { return status; }
    public void setStatus(ListingStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}