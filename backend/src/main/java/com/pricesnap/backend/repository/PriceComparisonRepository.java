package com.pricesnap.backend.repository;

import com.pricesnap.backend.entity.PriceComparison;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceComparisonRepository extends JpaRepository<PriceComparison, UUID> {}
