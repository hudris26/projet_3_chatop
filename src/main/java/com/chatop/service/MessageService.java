package com.chatop.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import com.chatop.dto.message.MessageRequest;
import com.chatop.dto.message.MessageResponse;
import com.chatop.entity.Message;
import com.chatop.entity.Rental;
import com.chatop.entity.User;
import com.chatop.repository.MessageRepository;
import com.chatop.repository.RentalRepository;
import com.chatop.repository.UserRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public MessageService(
            MessageRepository messageRepository,
            RentalRepository rentalRepository,
            UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public MessageResponse sendMessage(MessageRequest request, User authenticatedUser) {
        if (!authenticatedUser.getId().equals(request.userId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Cannot send a message for another user");
        }

        Rental rental = rentalRepository.findById(request.rentalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Rental not found"));
        User user = userRepository.findById(authenticatedUser.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        LocalDateTime now = LocalDateTime.now();
        Message message = new Message();
        message.setMessageText(request.message());
        message.setUser(user);
        message.setRental(rental);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);

        messageRepository.save(message);

        return new MessageResponse("Message send with success");
    }
}
