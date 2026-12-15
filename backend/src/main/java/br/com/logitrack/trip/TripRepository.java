package br.com.logitrack.trip;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TripRepository extends JpaRepository<Trip, Integer>, JpaSpecificationExecutor<Trip> {

    @Override
    @EntityGraph(attributePaths = {"veiculo"})
    Page<Trip> findAll(Specification<Trip> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"veiculo"})
    Optional<Trip> findWithVehicleById(Integer id);
}
