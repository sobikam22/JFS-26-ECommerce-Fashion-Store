package com.ecommerce.fashion_store.controller;

import com.ecommerce.fashion_store.dto.BestsellerDTO;
import com.ecommerce.fashion_store.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // GET /api/v1/reports/bestsellers?limit=5
    @GetMapping("/bestsellers")
    public ResponseEntity<List<BestsellerDTO>> getBestsellers(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(reportService.getBestsellers(limit));
    }
}
