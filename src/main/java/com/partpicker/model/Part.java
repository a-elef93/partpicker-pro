package com.partpicker.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** A single hardware item (or complete system) in the user's inventory. */
public class Part {

    /** Unsold items older than this many days are flagged as "stale". */
    public static final int STALE_AFTER_DAYS = 30;

    private Long id;
    private String name;
    private Category category;
    private Status status;
    private BigDecimal buyPrice;
    private BigDecimal sellPrice;
    private String condition;
    private LocalDate purchaseDate;
    private LocalDate soldDate;
    private String notes;

    public Part(Long id, String name, Category category, Status status,
                BigDecimal buyPrice, BigDecimal sellPrice, String condition,
                LocalDate purchaseDate, LocalDate soldDate, String notes) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.status = status;
        this.buyPrice = buyPrice;
        this.sellPrice = sellPrice;
        this.condition = condition;
        this.purchaseDate = purchaseDate;
        this.soldDate = soldDate;
        this.notes = notes;
    }

    /** Profit is only defined for sold parts that have a sell price. */
    public Optional<BigDecimal> profit() {
        if (status == Status.SOLD && sellPrice != null) {
            return Optional.of(sellPrice.subtract(buyPrice));
        }
        return Optional.empty();
    }

    /** Days the part has been sitting unsold. Empty for sold parts. */
    public Optional<Long> daysInStock(LocalDate today) {
        if (status == Status.SOLD || purchaseDate == null) {
            return Optional.empty();
        }
        return Optional.of(ChronoUnit.DAYS.between(purchaseDate, today));
    }

    public boolean isStale(LocalDate today) {
        return daysInStock(today).map(d -> d > STALE_AFTER_DAYS).orElse(false);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public BigDecimal getBuyPrice() { return buyPrice; }
    public void setBuyPrice(BigDecimal buyPrice) { this.buyPrice = buyPrice; }
    public BigDecimal getSellPrice() { return sellPrice; }
    public void setSellPrice(BigDecimal sellPrice) { this.sellPrice = sellPrice; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public LocalDate getSoldDate() { return soldDate; }
    public void setSoldDate(LocalDate soldDate) { this.soldDate = soldDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
