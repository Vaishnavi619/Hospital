package com.example.demo.serviceimpl;

import com.example.demo.ennums.MessageStatus;
import com.example.demo.entity.ContactMessage;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.repository.ContactMessageRepository;
import com.example.demo.service.ContactMessageService;
import com.example.demo.utility.ResponseStructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactMessageServiceImpl implements ContactMessageService {

    private static final Logger logger =
            LoggerFactory.getLogger(ContactMessageServiceImpl.class);

    private final ContactMessageRepository repository;
    public ContactMessageServiceImpl(ContactMessageRepository repository) {
        this.repository = repository;
    }

    // ================= SEND MESSAGE =================

    @Override
    public ResponseEntity<ResponseStructure<ContactMessage>> sendMessage(ContactMessage message) {

        logger.info("Sending contact message from {}", message.getEmail());

        // Manual validation check for Phone Number
        if (String.valueOf(message.getPhoneNumber()).length() != 10) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }

        // Set defaults
        message.setStatus(MessageStatus.NEW);
        message.setCreatedAt(LocalDateTime.now());
        message.setReply(null);

        ContactMessage saved = repository.save(message);

        ResponseStructure<ContactMessage> structure = new ResponseStructure<>();
        structure.setStatuscode(HttpStatus.CREATED.value());
        structure.setMessage("Message sent successfully");
        structure.setData(saved);

        return new ResponseEntity<>(structure, HttpStatus.CREATED);
    }
    // ================= GET ALL =================

    @Override
    public ResponseEntity<ResponseStructure<List<ContactMessage>>> getAllMessages() {

        logger.info("Fetching all contact messages");

        List<ContactMessage> messages = repository.findAll();

        if (messages.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No messages found");
        }

        ResponseStructure<List<ContactMessage>> structure =
                new ResponseStructure<>();

        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("All messages fetched");
        structure.setData(messages);

        return ResponseEntity.ok(structure);
    }

    // ================= GET BY STATUS =================

    @Override
    public ResponseEntity<ResponseStructure<List<ContactMessage>>> getMessagesByStatus(
            String status) {

        MessageStatus messageStatus;

        try {
            messageStatus = MessageStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }

        logger.info("Fetching messages with status {}", messageStatus);

        List<ContactMessage> messages =
                repository.findByStatus(messageStatus);

        if (messages.isEmpty()) {
            throw new NoDataFoundInDatabaseException(
                    "No messages with status " + status);
        }

        ResponseStructure<List<ContactMessage>> structure =
                new ResponseStructure<>();

        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Messages fetched by status");
        structure.setData(messages);

        return ResponseEntity.ok(structure);
    }

    // ================= REPLY =================

    @Override
    public ResponseEntity<ResponseStructure<ContactMessage>> replyToMessage(
            int id,
            String reply) {

        logger.info("Replying to message ID {}", id);

        ContactMessage message = repository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("Message not found"));

        message.setReply(reply);
        message.setStatus(MessageStatus.RESOLVED);

        ContactMessage updated = repository.save(message);

        ResponseStructure<ContactMessage> structure =
                new ResponseStructure<>();

        structure.setStatuscode(HttpStatus.OK.value());
        structure.setMessage("Reply sent successfully");
        structure.setData(updated);

        return ResponseEntity.ok(structure);
    }
}
