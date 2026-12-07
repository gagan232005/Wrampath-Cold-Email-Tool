package com.wrampath.repository;

import com.wrampath.entity.StartupMatch;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StartupMatchRepository extends JpaRepository<StartupMatch, Long> {
    List<StartupMatch> findByUserIdOrderByTotalScoreDesc(Long userId);
    List<StartupMatch> findByUserIdOrderByTotalScoreDesc(Long userId, Pageable pageable);
    Optional<StartupMatch> findByUserIdAndFounderId(Long userId, Long founderId);
    void deleteByUserId(Long userId);

    @Query("SELECT COALESCE(AVG(m.totalScore), 0) FROM StartupMatch m WHERE m.user.id = :userId")
    double findAverageScoreByUserId(@Param("userId") Long userId);
}
