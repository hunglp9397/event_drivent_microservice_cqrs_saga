package com.ecommerce.salesreport.repository;

import com.ecommerce.salesreport.entity.DailySalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailySalesSummaryRepository extends JpaRepository<DailySalesSummary, Long> {
    
    Optional<DailySalesSummary> findByReportDate(LocalDate date);
    
    @Query("SELECT d FROM DailySalesSummary d WHERE d.reportDate BETWEEN :startDate AND :endDate ORDER BY d.reportDate DESC")
    List<DailySalesSummary> findByDateRange(LocalDate startDate, LocalDate endDate);
}
