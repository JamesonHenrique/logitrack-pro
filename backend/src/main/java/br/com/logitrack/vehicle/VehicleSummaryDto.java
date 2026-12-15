package br.com.logitrack.vehicle;

public record VehicleSummaryDto(
        Integer id,
        String placa,
        String modelo,
        VehicleType tipo,
        Integer ano
) {
    public static VehicleSummaryDto from(Vehicle v) {
        return new VehicleSummaryDto(v.getId(), v.getPlaca(), v.getModelo(), v.getTipo(), v.getAno());
    }
}
