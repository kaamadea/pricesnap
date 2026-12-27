package com.pricesnap.backend.repository;

import com.pricesnap.backend.entity.ScanSession;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanSessionRepository extends JpaRepository<ScanSession, UUID> {}
