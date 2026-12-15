package br.com.logitrack.dashboard;

import br.com.logitrack.shared.BadRequestException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final Clock clock;

    public DashboardService(DashboardRepository dashboardRepository, Clock clock) {
        this.dashboardRepository = dashboardRepository;
        this.clock = clock;
    }

    public DashboardDto.Summary summary(Integer vehicleId) {
        LocalDate today = LocalDate.now(clock);
        YearMonth month = YearMonth.from(today);
        List<DashboardDto.VehicleUtilization> leaders = dashboardRepository.vehicleUtilization(1);
        DashboardDto.VehicleUtilization leader = leaders.isEmpty() ? null : leaders.getFirst();

        return new DashboardDto.Summary(
                dashboardRepository.totalKilometers(vehicleId),
                dashboardRepository.completedTripCount(),
                dashboardRepository.volumeByCategory(),
                leader,
                dashboardRepository.estimatedMaintenanceCost(month.atDay(1), month.plusMonths(1).atDay(1)),
                month
        );
    }

    public List<DashboardDto.MaintenanceItem> upcomingMaintenance(int limit) {
        if (limit < 1 || limit > 5) {
            throw new BadRequestException("limit", "O limite deve estar entre 1 e 5.");
        }
        return dashboardRepository.upcomingMaintenance(LocalDate.now(clock), limit);
    }

    public List<DashboardDto.VehicleUtilization> vehicleUtilization(int limit) {
        if (limit < 1 || limit > 20) {
            throw new BadRequestException("limit", "O limite deve estar entre 1 e 20.");
        }
        return dashboardRepository.vehicleUtilization(limit);
    }
}
