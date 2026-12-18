package com.chatop.dto.rental;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Données de modification d'une location")
public class RentalUpdateRequest {
    
    @Schema(description = "Nom de la location", example = "Appartement cosy")
    private String name;

    @Schema(description = "Description de la location", example = "Proche du centre")
    private String description;

    @Schema(description = "Prix", example = "120")
    private BigDecimal price;

    @Schema(description = "Surface", example = "45")
    private BigDecimal surface;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getSurface() {
        return surface;
    }

    public void setSurface(BigDecimal surface) {
        this.surface = surface;
    }
}
