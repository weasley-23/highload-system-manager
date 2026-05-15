package com.example.outfitservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "outfit_items")
@Data
public class OutfitItem {

    @EmbeddedId
    private OutfitItemId id = new OutfitItemId();

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 50, nullable = false)
    private OutfitRole role;

    @Column(name = "position_index", nullable = false)
    private int positionIndex;

    // Helper methods to access ID components
    public Long getOutfitId() {
        return id != null ? id.getOutfitId() : null;
    }

    public void setOutfitId(Long outfitId) {
        if (id == null) {
            id = new OutfitItemId();
        }
        id.setOutfitId(outfitId);
    }

    public Long getItemId() {
        return id != null ? id.getItemId() : null;
    }

    public void setItemId(Long itemId) {
        if (id == null) {
            id = new OutfitItemId();
        }
        id.setItemId(itemId);
    }
}
