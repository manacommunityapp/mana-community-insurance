package com.manacommunity.insurance.repository;

import com.manacommunity.insurance.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface InsuranceQuoteRepository extends JpaRepository<InsuranceQuote, Long> {
    List<InsuranceQuote> findByQuoteRequestId(Long quoteRequestId);
}

