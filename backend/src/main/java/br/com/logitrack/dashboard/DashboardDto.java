package br.com.logitrack.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public final class DashboardDto {

    private DashboardDto() {
    }

    public record Summary(
            BigDecimal totalKm,
            long completedTripCount,
            List<CategoryVolume> volumeByCategory,
            VehicleUtilization mostUsedVehicle,
            BigDecimal estimatedMaintenanceCost,
            YearMonth month
    ) {
    }

    public record CategoryVolume(String type, long tripCount) {
    }

    public record MaintenanceItem(
            Integer id,
            String plate,
            String model,
            String service,
            LocalDate startDate,
            LocalDate expectedEndDate,
            BigDecimal estimatedCost,
            String status
    ) {
    }

    public record VehicleUtilization(
            Integer vehicleId,
            String plate,
            String model,
            String type,
            BigDecimal totalKm
    ) {
    }
}
