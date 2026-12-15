package br.com.logitrack.vehicle;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vehicles")
@Tag(name = "Veículos", description = "Consulta de veículos de referência da frota")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    @Operation(summary = "Listar veículos com filtro opcional por tipo e busca")
    public List<VehicleSummaryDto> list(
            @RequestParam(required = false) VehicleType type,
            @RequestParam(required = false) String search
    ) {
        return vehicleService.listVehicles(type, search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter detalhes de um veículo")
    public VehicleSummaryDto getById(@PathVariable Integer id) {
        return vehicleService.getById(id);
    }
}
