-- Carga demonstrativa fictícia (preserva integralmente os registros originais da V1).
-- Datas relativas ao dia corrente para garantir cronograma e projeção mensal sempre ativos.

INSERT INTO veiculos (placa, modelo, tipo, ano) VALUES
('LOG-2024', 'Renault Master', 'LEVE', 2023),
('LOG-3090', 'Mercedes-Benz Actros', 'PESADO', 2024);

-- Viagens demonstrativas concluídas em rotas interestaduais fictícias (leves e pesados)
INSERT INTO viagens (veiculo_id, data_saida, data_chegada, origem, destino, km_percorrida) VALUES
((SELECT id FROM veiculos WHERE placa = 'KJG-1122'),
 (CURRENT_DATE - INTERVAL '18 days') + TIME '07:30:00',
 (CURRENT_DATE - INTERVAL '18 days') + TIME '12:15:00',
 'Natal', 'Recife', 286.40),
((SELECT id FROM veiculos WHERE placa = 'LMN-4455'),
 (CURRENT_DATE - INTERVAL '14 days') + TIME '05:00:00',
 (CURRENT_DATE - INTERVAL '13 days') + TIME '19:40:00',
 'Fortaleza', 'Salvador', 1185.00),
((SELECT id FROM veiculos WHERE placa = 'LOG-2024'),
 (CURRENT_DATE - INTERVAL '10 days') + TIME '08:15:00',
 (CURRENT_DATE - INTERVAL '10 days') + TIME '11:45:00',
 'Recife', 'João Pessoa', 122.80),
((SELECT id FROM veiculos WHERE placa = 'LOG-3090'),
 (CURRENT_DATE - INTERVAL '7 days') + TIME '04:30:00',
 (CURRENT_DATE - INTERVAL '6 days') + TIME '16:20:00',
 'Salvador', 'Belo Horizonte', 1372.50),
((SELECT id FROM veiculos WHERE placa = 'XYZ-9876'),
 (CURRENT_DATE - INTERVAL '4 days') + TIME '06:00:00',
 (CURRENT_DATE - INTERVAL '4 days') + TIME '18:30:00',
 'Belo Horizonte', 'São Paulo', 586.20),
((SELECT id FROM veiculos WHERE placa = 'ABC-1234'),
 (CURRENT_DATE - INTERVAL '2 days') + TIME '09:00:00',
 (CURRENT_DATE - INTERVAL '2 days') + TIME '13:10:00',
 'Natal', 'Mossoró', 281.00),
((SELECT id FROM veiculos WHERE placa = 'LOG-2024'),
 (CURRENT_DATE - INTERVAL '1 day') + TIME '07:45:00',
 (CURRENT_DATE - INTERVAL '1 day') + TIME '12:00:00',
 'Fortaleza', 'Sobral', 238.50);

-- Manutenções demonstrativas:
-- 1) Registros ancorados no mês corrente para projeção financeira realista
INSERT INTO manutencoes (veiculo_id, data_inicio, data_finalizacao, tipo_servico, custo_estimado, status) VALUES
((SELECT id FROM veiculos WHERE placa = 'KJG-1122'),
 DATE_TRUNC('month', CURRENT_DATE)::date,
 DATE_TRUNC('month', CURRENT_DATE)::date + 1,
 'Alinhamento e Balanceamento (Demo)', 420.00, 'CONCLUIDA'),
-- 2) Manutenção em realização já iniciada e ainda em andamento
((SELECT id FROM veiculos WHERE placa = 'LMN-4455'),
 CURRENT_DATE - 1,
 CURRENT_DATE + 2,
 'Manutenção Preventiva do Sistema Pneumático (Demo)', 2450.00, 'EM_REALIZACAO'),
-- 3) Pelo menos cinco manutenções futuras em dias distintos
((SELECT id FROM veiculos WHERE placa = 'ABC-1234'),
 CURRENT_DATE + 1,
 CURRENT_DATE + 1,
 'Troca de Óleo e Filtros (Demo)', 480.00, 'PENDENTE'),
((SELECT id FROM veiculos WHERE placa = 'LOG-2024'),
 CURRENT_DATE + 3,
 CURRENT_DATE + 4,
 'Revisão Elétrica e Faróis (Demo)', 790.00, 'PENDENTE'),
((SELECT id FROM veiculos WHERE placa = 'XYZ-9876'),
 CURRENT_DATE + 6,
 CURRENT_DATE + 8,
 'Inspeção de Embreagem e Transmissão (Demo)', 3200.00, 'PENDENTE'),
((SELECT id FROM veiculos WHERE placa = 'LOG-3090'),
 CURRENT_DATE + 9,
 CURRENT_DATE + 10,
 'Calibração de Tacógrafo e Freios (Demo)', 1650.00, 'PENDENTE'),
((SELECT id FROM veiculos WHERE placa = 'KJG-1122'),
 CURRENT_DATE + 12,
 CURRENT_DATE + 12,
 'Substituição de Pastilhas de Freio (Demo)', 920.00, 'PENDENTE');
