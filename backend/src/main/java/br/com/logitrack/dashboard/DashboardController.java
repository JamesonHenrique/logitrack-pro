package br.com.logitrack.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Indicadores calculados no PostgreSQL")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Resumo com indicadores da frota")
    public DashboardDto.Summary summary(@RequestParam(required = false) Integer vehicleId) {
        return dashboardService.summary(vehicleId);
    }

    @GetMapping("/maintenance-schedule")
    @Operation(summary = "Próximas manutenções pendentes ou em realização")
    public List<DashboardDto.MaintenanceItem> upcomingMaintenance(
            @RequestParam(defaultValue = "5") int limit
    ) {
        return dashboardService.upcomingMaintenance(limit);
    }

    @GetMapping("/vehicle-utilization")
    @Operation(summary = "Veículos ordenados pela quilometragem acumulada")
    public List<DashboardDto.VehicleUtilization> vehicleUtilization(
            @RequestParam(defaultValue = "5") int limit
    ) {
        return dashboardService.vehicleUtilization(limit);
    }
}
