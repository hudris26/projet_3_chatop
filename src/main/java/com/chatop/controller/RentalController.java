package com.chatop.controller;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;


import com.chatop.dto.rental.RentalCreationResponse;
import com.chatop.dto.rental.RentalsResponse;
import com.chatop.dto.rental.RentalResponse;
import com.chatop.service.RentalService;
import com.chatop.entity.User;


@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public RentalsResponse getAllRentals() {
        return rentalService.getAllRentals();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RentalCreationResponse createRental(
            @RequestParam("name") String name,
            @RequestParam("surface") BigDecimal surface,
            @RequestParam("price") BigDecimal price,
            @RequestParam("description") String description,
            @RequestParam("picture") MultipartFile picture,
            @AuthenticationPrincipal User owner) {

        return rentalService.createRental(
                name, surface, price, description, picture, owner);
    }

    @GetMapping("/{id}")
    public RentalResponse getRentalById(@PathVariable Integer id) {
        return rentalService.getRentalById(id);
    }
}