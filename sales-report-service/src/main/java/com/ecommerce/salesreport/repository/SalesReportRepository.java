package com.ecommerce.salesreport.repository;

import com.ecommerce.salesreport.entity.SalesReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SalesReportRepository extends JpaRepository<SalesReportEntity, Long> {
    
    List<SalesReportEntity> findByReportDate(LocalDate date);
    
    List<SalesReportEntity> findByProductId(Long productId);
    
    List<SalesReportEntity> findByUserId(Long userId);
    
    @Query("SELECT s FROM SalesReportEntity s WHERE s.reportDate BETWEEN :startDate AND :endDate")
    List<SalesReportEntity> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT s.productId, SUM(s.quantitySold) as totalQuantity, SUM(s.totalRevenue) as totalRevenue " +
           "FROM SalesReportEntity s WHERE s.reportDate BETWEEN :startDate AND :endDate " +
           "GROUP BY s.productId ORDER BY totalRevenue DESC")
    List<Object[]> findTopProductsByRevenue(LocalDate startDate, LocalDate endDate);
}
