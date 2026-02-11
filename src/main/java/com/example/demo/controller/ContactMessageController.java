package com.example.demo.controller;

import com.example.demo.entity.ContactMessage;
import com.example.demo.service.ContactMessageService;
import com.example.demo.utility.ResponseStructure;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "http://localhost:4200")
public class ContactMessageController {

    private final ContactMessageService service;

    public ContactMessageController(ContactMessageService service) {
        this.service = service;
    }

    // ================= PATIENT SEND =================

    @PostMapping("/send")
    public ResponseEntity<ResponseStructure<ContactMessage>> sendMessage(
            @Valid @RequestBody ContactMessage message) { // Added @Valid here
        return service.sendMessage(message);
    }

    // ================= ADMIN/RECEPTIONIST VIEW ALL =================

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','SUPER_ADMIN')")
    public ResponseEntity<ResponseStructure<List<ContactMessage>>> getAll() {

        return service.getAllMessages();
    }

    // ================= FILTER BY STATUS =================

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','SUPER_ADMIN')")
    public ResponseEntity<ResponseStructure<List<ContactMessage>>> getByStatus(
            @PathVariable String status) {

        return service.getMessagesByStatus(status);
    }

    // ================= REPLY =================

    @PutMapping("/reply/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','SUPER_ADMIN')")
    public ResponseEntity<ResponseStructure<ContactMessage>> reply(
            @PathVariable int id,
            @RequestBody String reply) {

        return service.replyToMessage(id, reply);
    }
}
