package com.ecommerce.salesreport.controller;

import com.ecommerce.salesreport.dto.DailySalesSummaryDTO;
import com.ecommerce.salesreport.dto.SalesReportDTO;
import com.ecommerce.salesreport.service.MaterializedViewSyncService;
import com.ecommerce.salesreport.service.SalesReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for Sales Report API
 * Demonstrates Materialized View Pattern - fast reads from pre-computed data
 */
@RestController
@RequestMapping("/sales-reports")
public class SalesReportController {

    @Autowired
    private SalesReportService salesReportService;
    
    @Autowired
    private MaterializedViewSyncService syncService;

    /**
     * Get sales report for a specific date
     * Reads from materialized view - very fast!
     */
    @GetMapping("/date/{date}")
    public ResponseEntity<List<SalesReportDTO>> getSalesReportByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<SalesReportDTO> reports = salesReportService.getSalesReportByDate(date);
        return ResponseEntity.ok(reports);
    }

    /**
     * Get sales report for a date range
     */
    @GetMapping("/range")
    public ResponseEntity<List<SalesReportDTO>> getSalesReportByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<SalesReportDTO> reports = salesReportService.getSalesReportByDateRange(startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    /**
     * Get daily sales summary for a specific date
     * Pre-computed aggregated data - instant response!
     */
    @GetMapping("/daily-summary/{date}")
    public ResponseEntity<DailySalesSummaryDTO> getDailySummary(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailySalesSummaryDTO summary = salesReportService.getDailySummary(date);
        if (summary == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(summary);
    }

    /**
     * Get daily sales summaries for a date range
     */
    @GetMapping("/daily-summaries")
    public ResponseEntity<List<DailySalesSummaryDTO>> getDailySummaries(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailySalesSummaryDTO> summaries = salesReportService.getDailySummaries(startDate, endDate);
        return ResponseEntity.ok(summaries);
    }

    /**
     * Get top products by revenue
     */
    @GetMapping("/top-products")
    public ResponseEntity<List<Object[]>> getTopProductsByRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<Object[]> topProducts = salesReportService.getTopProductsByRevenue(startDate, endDate);
        return ResponseEntity.ok(topProducts);
    }

    /**
     * Get sales report for a specific product
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<SalesReportDTO>> getSalesReportByProduct(@PathVariable Long productId) {
        List<SalesReportDTO> reports = salesReportService.getSalesReportByProduct(productId);
        return ResponseEntity.ok(reports);
    }

    /**
     * Get sales report for a specific user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SalesReportDTO>> getSalesReportByUser(@PathVariable Long userId) {
        List<SalesReportDTO> reports = salesReportService.getSalesReportByUser(userId);
        return ResponseEntity.ok(reports);
    }

    /**
     * Manual trigger to sync materialized view
     * In production, this would be event-driven or scheduled
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncMaterializedView() {
        syncService.syncMaterializedView();
        return ResponseEntity.ok("Materialized view sync initiated");
    }
}
