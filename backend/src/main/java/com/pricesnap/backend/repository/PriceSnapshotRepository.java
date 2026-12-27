package com.pricesnap.backend.repository;

import com.pricesnap.backend.entity.PriceSnapshot;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceSnapshotRepository extends JpaRepository<PriceSnapshot, UUID> {}
