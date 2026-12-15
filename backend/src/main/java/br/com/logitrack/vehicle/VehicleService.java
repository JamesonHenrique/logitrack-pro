package br.com.logitrack.vehicle;

import br.com.logitrack.shared.ResourceNotFoundException;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<VehicleSummaryDto> listVehicles(VehicleType type, String search) {
        String normalizedSearch = (search == null || search.isBlank())
                ? null
                : "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
        return vehicleRepository.findFiltered(type, normalizedSearch)
                .stream()
                .map(VehicleSummaryDto::from)
                .toList();
    }

    public VehicleSummaryDto getById(Integer id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado para o id " + id));
        return VehicleSummaryDto.from(vehicle);
    }
}
