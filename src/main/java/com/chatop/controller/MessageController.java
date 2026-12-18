package com.chatop.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatop.dto.message.MessageRequest;
import com.chatop.dto.message.MessageResponse;
import com.chatop.entity.User;
import com.chatop.service.MessageService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Sends a message from the authenticated user about a rental.
     *
     * @param request message details
     * @param user authenticated user
     * @return a message confirmation
     */
    @PostMapping
    public MessageResponse sendMessage(
            @RequestBody MessageRequest request,
            @AuthenticationPrincipal User user) {
        return messageService.sendMessage(request, user);
    }
}
