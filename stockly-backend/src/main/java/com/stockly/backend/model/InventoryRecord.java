package com.stockly.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * JPA entity mapped to the Stockly inventory table recording stock movements.
 */
@Entity
@Table(name = "inventory")
public class InventoryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "change_type", nullable = false, length = 30)
    private String changeType;

    @Column(name = "quantity_delta", nullable = false)
    private Integer quantityDelta;

    @Column(name = "resulting_stock", nullable = false)
    private Integer resultingStock;

    @Column(length = 255)
    private String note;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public InventoryRecord() {
    }

    public InventoryRecord(Product product, String changeType, Integer quantityDelta, Integer resultingStock, String note) {
        this.product = product;
        this.changeType = changeType;
        this.quantityDelta = quantityDelta;
        this.resultingStock = resultingStock;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getChangeType() {
        return changeType;
    }

    public Integer getQuantityDelta() {
        return quantityDelta;
    }

    public Integer getResultingStock() {
        return resultingStock;
    }

    public String getNote() {
        return note;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
