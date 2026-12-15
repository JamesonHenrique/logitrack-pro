package br.com.logitrack.trip;

import br.com.logitrack.shared.BadRequestException;
import br.com.logitrack.shared.ResourceNotFoundException;
import br.com.logitrack.vehicle.Vehicle;
import br.com.logitrack.vehicle.VehicleRepository;
import jakarta.persistence.criteria.JoinType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TripService {

    private static final int MAX_PAGE_SIZE = 100;

    private static final Map<String, String> ALLOWED_SORT_FIELDS = Map.of(
            "id", "id",
            "data_saida", "dataSaida",
            "dataSaida", "dataSaida",
            "data_chegada", "dataChegada",
            "dataChegada", "dataChegada",
            "origem", "origem",
            "destino", "destino",
            "km_percorrida", "kmPercorrida",
            "kmPercorrida", "kmPercorrida",
            "placa", "veiculo.placa"
    );

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;

    public TripService(TripRepository tripRepository, VehicleRepository vehicleRepository) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional(readOnly = true)
    public PagedResponseDto<TripResponseDto> list(
            int page,
            int size,
            String sortParam,
            String search,
            Integer vehicleId,
            LocalDate from,
            LocalDate to
    ) {
        if (page < 0) {
            throw new BadRequestException("page", "O índice da página não pode ser negativo.");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size", "O tamanho da página deve estar entre 1 e " + MAX_PAGE_SIZE + ".");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("from", "A data inicial não pode ser posterior à data final.");
        }

        Sort sort = parseSort(sortParam);
        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<Trip> spec = buildSpecification(search, vehicleId, from, to);

        Page<TripResponseDto> result = tripRepository.findAll(spec, pageable).map(TripResponseDto::from);
        return PagedResponseDto.from(result);
    }

    @Transactional(readOnly = true)
    public TripResponseDto getById(Integer id) {
        Trip trip = tripRepository.findWithVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Viagem não encontrada para o id " + id));
        return TripResponseDto.from(trip);
    }

    public TripResponseDto create(TripRequestDto request) {
        validateDates(request);
        Vehicle vehicle = findVehicle(request.veiculoId());
        Trip trip = new Trip(
                vehicle,
                request.dataSaida(),
                request.dataChegada(),
                request.origem().trim(),
                request.destino().trim(),
                request.kmPercorrida()
        );
        Trip saved = tripRepository.save(trip);
        return TripResponseDto.from(saved);
    }

    public TripResponseDto update(Integer id, TripRequestDto request) {
        validateDates(request);
        Trip trip = tripRepository.findWithVehicleById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Viagem não encontrada para o id " + id));
        Vehicle vehicle = findVehicle(request.veiculoId());
        trip.update(
                vehicle,
                request.dataSaida(),
                request.dataChegada(),
                request.origem().trim(),
                request.destino().trim(),
                request.kmPercorrida()
        );
        Trip saved = tripRepository.save(trip);
        return TripResponseDto.from(saved);
    }

    public void delete(Integer id) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Viagem não encontrada para o id " + id));
        tripRepository.delete(trip);
    }

    private Vehicle findVehicle(Integer vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado para o id " + vehicleId));
    }

    private void validateDates(TripRequestDto request) {
        if (request.dataChegada().isBefore(request.dataSaida())) {
            throw new BadRequestException(
                    "dataChegada",
                    "A data e hora de chegada não podem ser anteriores à saída."
            );
        }
    }

    private Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Order.desc("dataSaida"), Sort.Order.desc("id"));
        }
        String[] parts = sortParam.split(",");
        String rawField = parts[0].trim();
        String mappedField = ALLOWED_SORT_FIELDS.get(rawField);
        if (mappedField == null) {
            throw new BadRequestException("sort", "Campo de ordenação não permitido: " + rawField);
        }
        Sort.Direction direction = Sort.Direction.DESC;
        if (parts.length > 1) {
            String dir = parts[1].trim().toLowerCase(Locale.ROOT);
            if ("asc".equals(dir)) {
                direction = Sort.Direction.ASC;
            } else if (!"desc".equals(dir)) {
                throw new BadRequestException("sort", "Direção de ordenação inválida: " + dir);
            }
        }
        return Sort.by(new Sort.Order(direction, mappedField), Sort.Order.desc("id"));
    }

    private Specification<Trip> buildSpecification(
            String search,
            Integer vehicleId,
            LocalDate from,
            LocalDate to
    ) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            if (vehicleId != null) {
                predicates.add(cb.equal(root.get("veiculo").get("id"), vehicleId));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dataSaida"), from.atStartOfDay()));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dataSaida"), to.atTime(LocalTime.MAX)));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                var vehicleJoin = root.join("veiculo", JoinType.INNER);
                predicates.add(cb.or(
                        cb.like(cb.lower(vehicleJoin.get("placa")), pattern),
                        cb.like(cb.lower(root.get("origem")), pattern),
                        cb.like(cb.lower(root.get("destino")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
}
