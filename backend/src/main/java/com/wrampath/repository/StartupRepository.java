package com.wrampath.repository;

import com.wrampath.entity.Startup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StartupRepository extends JpaRepository<Startup, Long>, JpaSpecificationExecutor<Startup> {
    Optional<Startup> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT DISTINCT s.industry FROM Startup s ORDER BY s.industry")
    List<String> findDistinctIndustries();

    @Query("SELECT DISTINCT s.location FROM Startup s ORDER BY s.location")
    List<String> findDistinctLocations();

    @Query("SELECT DISTINCT s.fundingStage FROM Startup s WHERE s.fundingStage IS NOT NULL ORDER BY s.fundingStage")
    List<String> findDistinctFundingStages();

    @Query("SELECT DISTINCT s.employeeSize FROM Startup s WHERE s.employeeSize IS NOT NULL ORDER BY s.employeeSize")
    List<String> findDistinctEmployeeSizes();

    @Query("SELECT DISTINCT st.technologyName FROM StartupTechnology st ORDER BY st.technologyName")
    List<String> findDistinctTechnologies();
}
