package com.studentm.repository;

import com.studentm.model.ApiStatistics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ApiStatisticsRepository extends JpaRepository<ApiStatistics, Long> {
    Page<ApiStatistics> findByApiName(String apiName, Pageable pageable);

    Page<ApiStatistics> findByUsername(String username, Pageable pageable);

    @Query("SELECT a FROM ApiStatistics a WHERE a.invokeTime BETWEEN :startTime AND :endTime")
    Page<ApiStatistics> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    @Query("SELECT a.apiName, COUNT(a) as count FROM ApiStatistics a GROUP BY a.apiName ORDER BY count DESC")
    Page<Object[]> findApiCounts(Pageable pageable);
}
