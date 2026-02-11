package com.example.demo.service;


import com.example.demo.entity.ContactMessage;
import com.example.demo.utility.ResponseStructure;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface ContactMessageService {

    ResponseEntity<ResponseStructure<ContactMessage>> sendMessage(ContactMessage message);

    ResponseEntity<ResponseStructure<List<ContactMessage>>> getAllMessages();

    ResponseEntity<ResponseStructure<List<ContactMessage>>> getMessagesByStatus(String status);

    ResponseEntity<ResponseStructure<ContactMessage>> replyToMessage(int id, String reply);
}
