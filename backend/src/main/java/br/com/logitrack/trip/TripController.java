package br.com.logitrack.trip;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/trips")
@Tag(name = "Viagens", description = "Cadastro e consulta de viagens da frota")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping
    @Operation(summary = "Listar viagens com paginação e filtros")
    public PagedResponseDto<TripResponseDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "data_saida,desc") String sort,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer vehicleId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        return tripService.list(page, size, sort, search, vehicleId, from, to);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar uma viagem")
    public TripResponseDto getById(@PathVariable Integer id) {
        return tripService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar uma viagem")
    public TripResponseDto create(@Valid @RequestBody TripRequestDto request) {
        return tripService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uma viagem")
    public TripResponseDto update(@PathVariable Integer id, @Valid @RequestBody TripRequestDto request) {
        return tripService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir uma viagem")
    public void delete(@PathVariable Integer id) {
        tripService.delete(id);
    }
}
