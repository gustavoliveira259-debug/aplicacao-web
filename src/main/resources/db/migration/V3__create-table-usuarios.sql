create table usuarios (
    id bigserial primary key,
    login varchar(100) not null unique,
    senha varchar(255) not null
);

-- Usuario de teste usado para obter o token em POST /login
-- login: professor@medpro.com
-- senha: 123456
insert into usuarios (login, senha) values
    ('professor@medpro.com', '$2a$10$7Aqt1bvbsDNg5r8gp.wjH.8u2998wF3zTHG7K00rmgJD1IkWpx4T2');
