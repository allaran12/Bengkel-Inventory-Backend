package com.bengkel.inventory.module.dashboard.controller;

import com.bengkel.inventory.common.response.ApiResponse;
import com.bengkel.inventory.module.dashboard.dto.DashboardSummaryResponse;
import com.bengkel.inventory.module.dashboard.service.DashboardService;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @RequestParam(required = false) Optional<LocalDate> startDate,
            @RequestParam(required = false) Optional<LocalDate> endDate) {
        DashboardSummaryResponse data = dashboardService.getSummary(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Ringkasan dashboard berhasil diambil", data));
    }
}