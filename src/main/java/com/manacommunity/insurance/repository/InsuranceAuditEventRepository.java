package com.manacommunity.insurance.repository;

import com.manacommunity.insurance.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface InsuranceAuditEventRepository extends JpaRepository<InsuranceAuditEvent, Long> {
    Optional<InsuranceAuditEvent> findFirstByOrderByIdDesc();
    List<InsuranceAuditEvent> findByEntityTypeAndEntityIdOrderByIdAsc(String entityType, String entityId);
}

