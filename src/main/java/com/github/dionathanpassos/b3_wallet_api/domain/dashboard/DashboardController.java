package com.github.dionathanpassos.b3_wallet_api.domain.dashboard;


import com.github.dionathanpassos.b3_wallet_api.domain.dashboard.dto.DashboardAllocationDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.dashboard.dto.DashboardEvolutionDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.dashboard.dto.SummaryDashboardDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<SummaryDashboardDTO> getSummary() {
        SummaryDashboardDTO summary = dashboardService.getSummary();

        return ResponseEntity.ok(summary);

    }

    @GetMapping("/allocation")
    public ResponseEntity<DashboardAllocationDTO> getAllocation() {
        DashboardAllocationDTO allocation = dashboardService.getAllocation();

        return ResponseEntity.ok(allocation);
    }

    @GetMapping("/evolution")
    public ResponseEntity<List<DashboardEvolutionDTO>> getEvolution(
            @RequestParam(required = false) Long accountId,
            @RequestParam(defaultValue = "TWELVE_MONTHS") EvolutionPeriod period
    ) {
        List<DashboardEvolutionDTO> evolution = dashboardService.getEvolution(accountId, period);

        return ResponseEntity.ok(evolution);

    }
}
