package com.chatop.service;

import org.springframework.stereotype.Service;

import com.chatop.dto.rental.RentalResponse;
import com.chatop.dto.rental.RentalsResponse;
import com.chatop.repository.RentalRepository;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.web.multipart.MultipartFile;

import com.chatop.dto.rental.RentalCreationResponse;
import com.chatop.entity.Rental;
import com.chatop.entity.User;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final RentalImageStorageService imageStorageService;

    public RentalService(
            RentalRepository rentalRepository,
            RentalImageStorageService imageStorageService) {
        this.rentalRepository = rentalRepository;
        this.imageStorageService = imageStorageService;
    }

    @Transactional(readOnly = true)
    public RentalsResponse getAllRentals() {
        var rentals = rentalRepository.findAll()
                .stream()
                .map(RentalResponse::from)
                .toList();

        return new RentalsResponse(rentals);
    }

    @Transactional
    public RentalCreationResponse createRental(
            String name,
            BigDecimal surface,
            BigDecimal price,
            String description,
            MultipartFile picture,
            User owner) {

        String picturePath = imageStorageService.store(picture);
        LocalDateTime now = LocalDateTime.now();

        Rental rental = new Rental();
        rental.setName(name);
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setDescription(description);
        rental.setPicture(picturePath);
        rental.setOwner(owner);
        rental.setCreatedAt(now);
        rental.setUpdatedAt(now);

        rentalRepository.save(rental);

        return new RentalCreationResponse("Rental created !");
    }
}