package com.example.demo.repository;

import com.example.demo.ennums.MessageStatus;
import com.example.demo.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactMessageRepository
        extends JpaRepository<ContactMessage, Integer> {

    List<ContactMessage> findByStatus(MessageStatus status);
}
