package com.wrampath.repository;

import com.wrampath.entity.Founder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FounderRepository extends JpaRepository<Founder, Long> {
    List<Founder> findByStartupId(Long startupId);
    Optional<Founder> findByStartupIdAndFounderNameIgnoreCase(Long startupId, String founderName);

    @Query("""
        SELECT DISTINCT f FROM Founder f
        JOIN FETCH f.startup s
        LEFT JOIN f.skills fs
        WHERE (:q IS NULL OR LOWER(f.founderName) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(f.designation) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(s.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(s.industry) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(fs.skillName) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:industry IS NULL OR LOWER(s.industry) = LOWER(:industry))
          AND (:location IS NULL OR LOWER(s.location) = LOWER(:location))
        """)
    Page<Founder> searchFounders(@Param("q") String q,
                                 @Param("industry") String industry,
                                 @Param("location") String location,
                                 Pageable pageable);
}
