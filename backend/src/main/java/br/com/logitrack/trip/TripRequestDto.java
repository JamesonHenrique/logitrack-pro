package br.com.logitrack.trip;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TripRequestDto(
        @NotNull(message = "Selecione um veículo.")
        Integer veiculoId,

        @NotNull(message = "Informe a data e hora de saída.")
        LocalDateTime dataSaida,

        @NotNull(message = "Informe a data e hora de chegada.")
        LocalDateTime dataChegada,

        @NotBlank(message = "Informe a cidade de origem.")
        @Size(max = 100, message = "A origem deve ter no máximo 100 caracteres.")
        String origem,

        @NotBlank(message = "Informe a cidade de destino.")
        @Size(max = 100, message = "O destino deve ter no máximo 100 caracteres.")
        String destino,

        @NotNull(message = "Informe a quilometragem percorrida.")
        @DecimalMin(value = "0.00", message = "A quilometragem não pode ser negativa.")
        @DecimalMax(value = "9999999.99", message = "A quilometragem excede o limite permitido.")
        BigDecimal kmPercorrida
) {
}
