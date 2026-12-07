package com.wrampath.repository;

import com.wrampath.entity.OutreachHistory;
import com.wrampath.entity.OutreachStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OutreachHistoryRepository extends JpaRepository<OutreachHistory, Long> {
    List<OutreachHistory> findByUserIdOrderByUpdatedAtDesc(Long userId);
    List<OutreachHistory> findByUserIdAndStatusOrderByUpdatedAtDesc(Long userId, OutreachStatus status);
    Optional<OutreachHistory> findByIdAndUserId(Long id, Long userId);
    long countByUserIdAndStatus(Long userId, OutreachStatus status);
}
