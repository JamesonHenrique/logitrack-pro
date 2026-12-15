package br.com.logitrack.vehicle;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {

    @Query("""
            SELECT v FROM Vehicle v
            WHERE (:type IS NULL OR v.tipo = :type)
              AND (:search IS NULL OR LOWER(v.placa) LIKE :search OR LOWER(v.modelo) LIKE :search)
            ORDER BY v.placa ASC
            """)
    List<Vehicle> findFiltered(@Param("type") VehicleType type, @Param("search") String search);
}
