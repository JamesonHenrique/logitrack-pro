package br.com.logitrack.trip;

import br.com.logitrack.vehicle.VehicleSummaryDto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TripResponseDto(
        Integer id,
        VehicleSummaryDto veiculo,
        LocalDateTime dataSaida,
        LocalDateTime dataChegada,
        String origem,
        String destino,
        BigDecimal kmPercorrida
) {
    public static TripResponseDto from(Trip trip) {
        return new TripResponseDto(
                trip.getId(),
                VehicleSummaryDto.from(trip.getVeiculo()),
                trip.getDataSaida(),
                trip.getDataChegada(),
                trip.getOrigem(),
                trip.getDestino(),
                trip.getKmPercorrida()
        );
    }
}
