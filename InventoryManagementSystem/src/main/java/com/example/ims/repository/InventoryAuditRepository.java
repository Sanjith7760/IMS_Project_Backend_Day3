package com.example.ims.repository;

import com.example.ims.model.InventoryAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryAuditRepository extends JpaRepository<InventoryAudit, Long> {
    List<InventoryAudit> findByProductIdOrderByCreatedAtDesc(Long productId);
}