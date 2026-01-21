package com.ecommerce.salesreport.service;

import com.ecommerce.salesreport.dto.DailySalesSummaryDTO;
import com.ecommerce.salesreport.dto.SalesReportDTO;
import com.ecommerce.salesreport.entity.DailySalesSummary;
import com.ecommerce.salesreport.entity.SalesReportEntity;
import com.ecommerce.salesreport.repository.DailySalesSummaryRepository;
import com.ecommerce.salesreport.repository.SalesReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for reading from materialized views
 * Fast read operations without calling multiple services
 */
@Service
public class SalesReportService {

    @Autowired
    private SalesReportRepository salesReportRepository;
    
    @Autowired
    private DailySalesSummaryRepository dailySalesSummaryRepository;

    /**
     * Get sales report for a specific date
     * Reads from materialized view - very fast!
     */
    public List<SalesReportDTO> getSalesReportByDate(LocalDate date) {
        List<SalesReportEntity> reports = salesReportRepository.findByReportDate(date);
        return reports.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get sales report for a date range
     * Reads from materialized view - optimized query!
     */
    public List<SalesReportDTO> getSalesReportByDateRange(LocalDate startDate, LocalDate endDate) {
        List<SalesReportEntity> reports = salesReportRepository.findByDateRange(startDate, endDate);
        return reports.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get daily sales summary for a specific date
     * Pre-computed aggregated data - instant response!
     */
    public DailySalesSummaryDTO getDailySummary(LocalDate date) {
        return dailySalesSummaryRepository.findByReportDate(date)
            .map(this::toSummaryDTO)
            .orElse(null);
    }

    /**
     * Get daily sales summaries for a date range
     */
    public List<DailySalesSummaryDTO> getDailySummaries(LocalDate startDate, LocalDate endDate) {
        List<DailySalesSummary> summaries = dailySalesSummaryRepository.findByDateRange(startDate, endDate);
        return summaries.stream()
            .map(this::toSummaryDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get top products by revenue
     * Aggregated data from materialized view
     */
    public List<Object[]> getTopProductsByRevenue(LocalDate startDate, LocalDate endDate) {
        return salesReportRepository.findTopProductsByRevenue(startDate, endDate);
    }

    /**
     * Get sales report for a specific product
     */
    public List<SalesReportDTO> getSalesReportByProduct(Long productId) {
        List<SalesReportEntity> reports = salesReportRepository.findByProductId(productId);
        return reports.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get sales report for a specific user
     */
    public List<SalesReportDTO> getSalesReportByUser(Long userId) {
        List<SalesReportEntity> reports = salesReportRepository.findByUserId(userId);
        return reports.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private SalesReportDTO toDTO(SalesReportEntity entity) {
        return new SalesReportDTO(
            entity.getId(),
            entity.getReportDate(),
            entity.getProductId(),
            entity.getProductName(),
            entity.getUserId(),
            entity.getUserName(),
            entity.getQuantitySold(),
            entity.getTotalRevenue(),
            entity.getAveragePrice()
        );
    }

    private DailySalesSummaryDTO toSummaryDTO(DailySalesSummary summary) {
        return new DailySalesSummaryDTO(
            summary.getId(),
            summary.getReportDate(),
            summary.getTotalOrders(),
            summary.getTotalItemsSold(),
            summary.getTotalRevenue(),
            summary.getUniqueCustomers(),
            summary.getUniqueProducts()
        );
    }
}
