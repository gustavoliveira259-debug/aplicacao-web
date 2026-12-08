-- Dados iniciais para facilitar os testes das regras de agendamento.
-- Os registros inativos existem para exercitar as regras de medico/paciente inativo.

insert into medicos (nome, email, telefone, crm, especialidade, logradouro, bairro, cep, numero, complemento, cidade, uf, ativo) values
    ('Ana Souza',     'ana.souza@medpro.com',     '16988880001', '100001', 'CARDIOLOGIA',  'Rua das Palmeiras',  'Centro',      '14801010', '100', null,       'Araraquara', 'SP', true),
    ('Bruno Lima',    'bruno.lima@medpro.com',    '16988880002', '100002', 'ORTOPEDIA',    'Avenida Brasil',     'Jardim Paulista', '14802020', '250', 'Sala 4',  'Araraquara', 'SP', true),
    ('Carla Mendes',  'carla.mendes@medpro.com',  '16988880003', '100003', 'GINECOLOGIA',  'Rua Sete de Setembro', 'Vila Xavier', '14803030', '480', null,      'Araraquara', 'SP', true),
    ('Diego Rocha',   'diego.rocha@medpro.com',   '16988880004', '100004', 'DERMATOLOGIA', 'Rua Padre Duarte',   'Centro',      '14804040', '75',  'Conj. 12', 'Araraquara', 'SP', true),
    ('Elisa Prado',   'elisa.prado@medpro.com',   '16988880005', '100005', 'CARDIOLOGIA',  'Rua Carlos Gomes',   'Santa Angelina', '14805050', '310', null,    'Araraquara', 'SP', false);

insert into pacientes (nome, email, telefone, cpf, logradouro, bairro, cep, numero, complemento, cidade, uf, ativo) values
    ('Fernanda Alves', 'fernanda.alves@email.com', '16977770001', '11122233344', 'Rua Gonçalves Dias', 'Centro',      '14806060', '12',  null,      'Araraquara', 'SP', true),
    ('Gabriel Santos', 'gabriel.santos@email.com', '16977770002', '22233344455', 'Avenida Bento Dias', 'Vila Melhado', '14807070', '908', 'Apto 31', 'Araraquara', 'SP', true),
    ('Helena Costa',   'helena.costa@email.com',   '16977770003', '33344455566', 'Rua Expedicionários', 'Jardim Nova', '14808080', '440', null,     'Araraquara', 'SP', true),
    ('Igor Nogueira',  'igor.nogueira@email.com',  '16977770004', '44455566677', 'Rua Itália',          'Jardim Pinheiros', '14809090', '66', null, 'Araraquara', 'SP', false);
