package com.claimsplatform.statistics.web;

import com.claimsplatform.statistics.service.ClaimStatistics;
import com.claimsplatform.statistics.service.ClaimStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/statistics")
@Tag(name = "Administration")
public class StatisticsAdminController {

    private final ClaimStatisticsService statisticsService;

    public StatisticsAdminController(ClaimStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    @Operation(summary = "Claim volumes and processing time for claims declared in the period")
    public ClaimStatistics statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statisticsService.compute(from, to);
    }
}
