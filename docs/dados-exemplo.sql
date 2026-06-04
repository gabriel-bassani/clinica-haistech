

INSERT INTO pacientes (nome, data_nascimento, cpf, email, telefone, endereco, tipo_sanguineo, alergias, criado_em, atualizado_em)
VALUES
  ('Maria Aparecida Silva',  '1978-04-12', '11122233344', 'maria.silva@email.com',   '85991112233', 'Rua das Flores, 100, Fortaleza - CE', 'A_POS',  'Penicilina',           NOW(), NOW()),
  ('João Carlos Oliveira',   '1965-09-30', '22233344455', 'joao.oliveira@email.com', '85992223344', 'Av. Bezerra de Menezes, 500, Fortaleza - CE', 'O_NEG', null,       NOW(), NOW()),
  ('Ana Paula Ferreira',     '1992-01-20', '33344455566', 'ana.ferreira@email.com',  '85993334455', 'Rua Monsenhor Bruno, 200, Fortaleza - CE',   'B_POS', 'Dipirona, AAS', NOW(), NOW())
ON CONFLICT (cpf) DO NOTHING;

INSERT INTO evolucoes_clinicas (paciente_id, titulo, descricao, tipo, profissional_responsavel, prescricao, criado_em)
SELECT
  p.id,
  'Consulta de rotina',
  'Paciente relata cansaço frequente e dores de cabeça. Pressão arterial: 130/85 mmHg. Frequência cardíaca: 78 bpm. Ausculta pulmonar sem alterações.',
  'CONSULTA',
  'Dr. Roberto Mendes',
  'Losartana 50mg 1x ao dia. Retorno em 30 dias.',
  NOW() - INTERVAL '15 days'
FROM pacientes p WHERE p.cpf = '11122233344'
ON CONFLICT DO NOTHING;

INSERT INTO evolucoes_clinicas (paciente_id, titulo, descricao, tipo, profissional_responsavel, prescricao, criado_em)
SELECT
  p.id,
  'Resultado de exames laboratoriais',
  'Hemograma completo: normal. Glicemia em jejum: 98 mg/dL. Colesterol total: 210 mg/dL (LDL 130, HDL 45). Triglicérides: 180 mg/dL.',
  'EXAME',
  'Dra. Cláudia Rocha',
  'Orientação nutricional. Redução de carboidratos simples e gorduras saturadas.',
  NOW() - INTERVAL '5 days'
FROM pacientes p WHERE p.cpf = '11122233344'
ON CONFLICT DO NOTHING;
