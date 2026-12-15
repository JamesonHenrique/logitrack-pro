package br.com.logitrack.trip;

import br.com.logitrack.vehicle.Vehicle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "viagens")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Vehicle veiculo;

    @Column(name = "data_saida", nullable = false)
    private LocalDateTime dataSaida;

    @Column(name = "data_chegada")
    private LocalDateTime dataChegada;

    @Column(name = "origem", length = 100)
    private String origem;

    @Column(name = "destino", length = 100)
    private String destino;

    @Column(name = "km_percorrida", precision = 10, scale = 2)
    private BigDecimal kmPercorrida;

    protected Trip() {
    }

    public Trip(
            Vehicle veiculo,
            LocalDateTime dataSaida,
            LocalDateTime dataChegada,
            String origem,
            String destino,
            BigDecimal kmPercorrida
    ) {
        this.veiculo = veiculo;
        this.dataSaida = dataSaida;
        this.dataChegada = dataChegada;
        this.origem = origem;
        this.destino = destino;
        this.kmPercorrida = kmPercorrida;
    }

    public void update(
            Vehicle veiculo,
            LocalDateTime dataSaida,
            LocalDateTime dataChegada,
            String origem,
            String destino,
            BigDecimal kmPercorrida
    ) {
        this.veiculo = veiculo;
        this.dataSaida = dataSaida;
        this.dataChegada = dataChegada;
        this.origem = origem;
        this.destino = destino;
        this.kmPercorrida = kmPercorrida;
    }

    public Integer getId() {
        return id;
    }

    public Vehicle getVeiculo() {
        return veiculo;
    }

    public LocalDateTime getDataSaida() {
        return dataSaida;
    }

    public LocalDateTime getDataChegada() {
        return dataChegada;
    }

    public String getOrigem() {
        return origem;
    }

    public String getDestino() {
        return destino;
    }

    public BigDecimal getKmPercorrida() {
        return kmPercorrida;
    }
}
