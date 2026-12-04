package com.chatop.service;

import org.springframework.stereotype.Service;

import com.chatop.dto.rental.RentalResponse;
import com.chatop.dto.rental.RentalsResponse;
import com.chatop.repository.RentalRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository rentalRepository) {
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public RentalsResponse getAllRentals() {
        var rentals = rentalRepository.findAll()
                .stream()
                .map(RentalResponse::from)
                .toList();

        return new RentalsResponse(rentals);
    }
}