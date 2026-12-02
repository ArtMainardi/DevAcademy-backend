package com.example.trabalho.correction.repository;

import com.example.trabalho.correction.model.CorrectionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CorrectionHistoryRepository extends JpaRepository<CorrectionHistory, Long> {

    List<CorrectionHistory> findByCorrectionRequestIdOrderByChangedAtAsc(Long correctionRequestId);
}