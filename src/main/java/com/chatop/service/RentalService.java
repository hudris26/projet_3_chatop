package com.chatop.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.chatop.dto.rental.RentalCreationResponse;
import com.chatop.dto.rental.RentalUpdateResponse;
import com.chatop.dto.rental.RentalResponse;
import com.chatop.dto.rental.RentalUpdateRequest;

import com.chatop.dto.rental.RentalsResponse;
import com.chatop.repository.RentalRepository;

import com.chatop.entity.Rental;
import com.chatop.entity.User;


import java.math.BigDecimal;
import java.time.LocalDateTime;



@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final RentalImageStorageService imageStorageService;

    public RentalService(RentalRepository rentalRepository, RentalImageStorageService imageStorageService) {
        this.rentalRepository = rentalRepository;
        this.imageStorageService = imageStorageService;
    }

    @Transactional(readOnly = true)
    public RentalsResponse getAllRentals() {
        var rentals = rentalRepository.findAll()
                .stream()
                .map(rental -> RentalResponse.from(rental, rental.getPicture()))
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

    @Transactional(readOnly = true)
    public RentalResponse getRentalById(Integer rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rental not found"));

        return RentalResponse.from(rental, rental.getPicture());
    }

    @Transactional
    public RentalUpdateResponse updateRental(@RequestBody RentalUpdateRequest request,
                                             @AuthenticationPrincipal User owner, 
                                             Integer id) {

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rental not found"));

        if (!rental.getOwner().getId().equals(owner.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not the owner of this rental");
        }


        if (request.getName() != null) {
            rental.setName(request.getName());
        }
        if (request.getSurface() != null) {
            rental.setSurface(request.getSurface());
        }
        if (request.getPrice() != null) {
            rental.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            rental.setDescription(request.getDescription());
        }
        rental.setUpdatedAt(LocalDateTime.now());

        rentalRepository.save(rental);

        return new RentalUpdateResponse("Rental updated !");
    }

}