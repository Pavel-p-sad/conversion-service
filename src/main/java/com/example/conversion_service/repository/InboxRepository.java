package com.example.conversion_service.repository;
import com.example.conversion_service.entity.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InboxRepository extends JpaRepository<InboxEvent, String> {
}