package com.example.trabalho.correction.repository;

import com.example.trabalho.correction.enums.CorrectionStatus;
import com.example.trabalho.correction.model.CorrectionRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CorrectionRequestRepository extends JpaRepository<CorrectionRequest, Long> {

    List<CorrectionRequest> findByContentIdOrderByCreatedAtDesc(Long contentId);

    List<CorrectionRequest> findByContentOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<CorrectionRequest> findByContentOwnerIdAndStatusOrderByCreatedAtDesc(
            Long ownerId, CorrectionStatus status);

    List<CorrectionRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);

    long countByContentOwnerIdAndStatusIn(Long ownerId, List<CorrectionStatus> statuses);
}