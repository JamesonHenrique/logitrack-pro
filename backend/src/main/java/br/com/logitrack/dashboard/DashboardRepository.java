package br.com.logitrack.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BigDecimal totalKilometers(Integer vehicleId) {
        String sql = """
                SELECT COALESCE(SUM(v.km_percorrida), 0.00)
                FROM viagens v
                WHERE CAST(? AS INTEGER) IS NULL OR v.veiculo_id = ?
                """;
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, vehicleId, vehicleId);
    }

    public long completedTripCount() {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM viagens WHERE data_chegada IS NOT NULL",
                Long.class
        );
        return count == null ? 0 : count;
    }

    public List<DashboardDto.CategoryVolume> volumeByCategory() {
        String sql = """
                WITH categories(tipo) AS (VALUES ('LEVE'), ('PESADO'))
                SELECT c.tipo, COUNT(t.id) AS total_viagens
                FROM categories c
                LEFT JOIN veiculos v ON v.tipo = c.tipo
                LEFT JOIN viagens t
                  ON t.veiculo_id = v.id
                 AND t.data_chegada IS NOT NULL
                GROUP BY c.tipo
                ORDER BY c.tipo
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DashboardDto.CategoryVolume(
                rs.getString("tipo"),
                rs.getLong("total_viagens")
        ));
    }

    public List<DashboardDto.MaintenanceItem> upcomingMaintenance(LocalDate today, int limit) {
        String sql = """
                SELECT m.id, v.placa, v.modelo, m.tipo_servico, m.data_inicio,
                       m.data_finalizacao, m.custo_estimado, m.status
                FROM manutencoes m
                JOIN veiculos v ON v.id = m.veiculo_id
                WHERE m.status IN ('PENDENTE', 'EM_REALIZACAO')
                  AND (
                    m.data_inicio >= ?
                    OR (m.status = 'EM_REALIZACAO'
                        AND (m.data_finalizacao IS NULL OR m.data_finalizacao >= ?))
                  )
                ORDER BY m.data_inicio ASC, m.id ASC
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DashboardDto.MaintenanceItem(
                rs.getInt("id"),
                rs.getString("placa"),
                rs.getString("modelo"),
                rs.getString("tipo_servico"),
                rs.getObject("data_inicio", LocalDate.class),
                rs.getObject("data_finalizacao", LocalDate.class),
                rs.getBigDecimal("custo_estimado"),
                rs.getString("status")
        ), today, today, limit);
    }

    public List<DashboardDto.VehicleUtilization> vehicleUtilization(int limit) {
        String sql = """
                SELECT v.id, v.placa, v.modelo, v.tipo,
                       COALESCE(SUM(t.km_percorrida), 0.00) AS total_km
                FROM veiculos v
                LEFT JOIN viagens t ON t.veiculo_id = v.id
                GROUP BY v.id, v.placa, v.modelo, v.tipo
                ORDER BY total_km DESC, v.placa ASC
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new DashboardDto.VehicleUtilization(
                rs.getInt("id"),
                rs.getString("placa"),
                rs.getString("modelo"),
                rs.getString("tipo"),
                rs.getBigDecimal("total_km")
        ), limit);
    }

    public BigDecimal estimatedMaintenanceCost(LocalDate monthStart, LocalDate nextMonthStart) {
        String sql = """
                SELECT COALESCE(SUM(m.custo_estimado), 0.00)
                FROM manutencoes m
                WHERE m.data_inicio >= ? AND m.data_inicio < ?
                """;
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, monthStart, nextMonthStart);
    }
}
