-- Índices de consulta para viagens e manutenções
CREATE INDEX idx_viagens_veiculo_saida ON viagens (veiculo_id, data_saida);
CREATE INDEX idx_viagens_data_saida ON viagens (data_saida);
CREATE INDEX idx_manutencoes_status_inicio ON manutencoes (status, data_inicio);
CREATE INDEX idx_manutencoes_data_inicio ON manutencoes (data_inicio);

-- Restrições de integridade sem invalidar o baseline histórico
ALTER TABLE viagens
    ADD CONSTRAINT chk_viagens_km_non_negative
        CHECK (km_percorrida IS NULL OR km_percorrida >= 0),
    ADD CONSTRAINT chk_viagens_chegada_gte_saida
        CHECK (data_chegada IS NULL OR data_chegada >= data_saida);

ALTER TABLE manutencoes
    ADD CONSTRAINT chk_manutencoes_custo_non_negative
        CHECK (custo_estimado IS NULL OR custo_estimado >= 0),
    ADD CONSTRAINT chk_manutencoes_finalizacao_gte_inicio
        CHECK (data_finalizacao IS NULL OR data_finalizacao >= data_inicio),
    ADD CONSTRAINT chk_manutencoes_status_valid
        CHECK (status IN ('PENDENTE', 'EM_REALIZACAO', 'CONCLUIDA'));

-- Proteção contra exclusão de veículo que possua histórico de viagens ou manutenções
ALTER TABLE viagens
    DROP CONSTRAINT viagens_veiculo_id_fkey,
    ADD CONSTRAINT viagens_veiculo_id_fkey
        FOREIGN KEY (veiculo_id) REFERENCES veiculos (id) ON DELETE RESTRICT;

ALTER TABLE manutencoes
    DROP CONSTRAINT manutencoes_veiculo_id_fkey,
    ADD CONSTRAINT manutencoes_veiculo_id_fkey
        FOREIGN KEY (veiculo_id) REFERENCES veiculos (id) ON DELETE RESTRICT;
