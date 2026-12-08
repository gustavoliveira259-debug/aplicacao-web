# MedPro API

API REST da clínica MedPro — Projeto 2 da disciplina de Aplicações Web
(Faculdade de Tecnologia SENAI Antonio Adolpho Lobbe, CST em Análise e Desenvolvimento de Sistemas).

A API cobre o cadastro de médicos e pacientes, a autenticação com JWT e a
funcionalidade de **consultas**: agendamento com regras de negócio, cancelamento
com motivo e listagem paginada.

## Stack

| Item | Versão |
|---|---|
| Java | 21 (imagem Docker) |
| Spring Boot | 4.1.1 |
| Spring Security + JWT | java-jwt (Auth0) |
| Banco de dados | PostgreSQL 16 |
| Migrations | Flyway |
| Build | Maven (wrapper incluído) |

## Rodando localmente

Requisito: Docker com Compose.

```bash
docker compose up -d --build
```

Sobem dois contêineres: `medpro-db` (PostgreSQL) e `medpro-api` (a API, em
http://localhost:8080). O Flyway cria o schema e grava os dados de teste na
primeira subida.

Para acompanhar os logs e para derrubar o ambiente:

```bash
docker compose logs -f api
docker compose down          # mantém os dados
docker compose down -v       # apaga também o volume do banco
```

## Credenciais de teste

Gravadas na migration `V3__create-table-usuarios.sql`:

| login | senha |
|---|---|
| `professor@medpro.com` | `123456` |

A migration `V5__insert-dados-para-teste.sql` cadastra 5 médicos (ids 1 a 5) e
4 pacientes (ids 1 a 4). O **médico 5** e o **paciente 4** estão inativos de
propósito, para permitir testar as regras de médico/paciente inativo.

## Variáveis de ambiente

| Variável | Obrigatória | Descrição |
|---|---|---|
| `DB_URL` | sim | URL JDBC do banco, ex. `jdbc:postgresql://host:5432/medpro` |
| `DB_USER` | sim | Usuário do banco |
| `DB_PASSWORD` | sim | Senha do banco |
| `JWT_SECRET` | não | Segredo de assinatura do token (há um padrão para desenvolvimento) |
| `PORT` | não | Porta HTTP (padrão `8080`); no Render é injetada automaticamente |

## Autenticação

`POST /login` é a **única** rota pública. Todas as demais exigem o header
`Authorization: Bearer <token>`; sem token a resposta é `401 Unauthorized`.

```bash
# obter o token
curl -s -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"login":"professor@medpro.com","senha":"123456"}'
# -> {"token":"eyJhbGciOi..."}
```

```bash
TOKEN=<cole o token aqui>
```

## Endpoints de consultas

### Agendar — `POST /consultas`

O médico é **opcional**. Quando não informado, a API sorteia um médico ativo
que esteja livre naquela data/hora.

```bash
# com médico escolhido
curl -i -X POST http://localhost:8080/consultas \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"idPaciente":1,"idMedico":1,"data":"2027-01-04T10:00:00"}'

# sem médico (a API sorteia)
curl -i -X POST http://localhost:8080/consultas \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"idPaciente":2,"data":"2027-01-05T09:00:00"}'
```

Resposta `201 Created`, com o header `Location: /consultas/{id}` e o corpo:

```json
{
  "id": 1,
  "idMedico": 1,
  "medico": "Ana Souza",
  "idPaciente": 1,
  "paciente": "Fernanda Alves",
  "data": "2027-01-04T10:00:00",
  "motivoCancelamento": null
}
```

### Listar — `GET /consultas`

Paginada e ordenada por data/hora. Aceita `page`, `size` e `sort`.

```bash
curl -s "http://localhost:8080/consultas?size=10&page=0" \
  -H "Authorization: Bearer $TOKEN"
```

```json
{
  "content": [
    {
      "id": 1,
      "paciente": "Fernanda Alves",
      "medico": "Ana Souza",
      "data": "2027-01-04T10:00:00",
      "cancelada": true,
      "motivoCancelamento": "PACIENTE_DESISTIU"
    }
  ],
  "totalElements": 1
}
```

As consultas canceladas são identificadas pelo par `cancelada` /
`motivoCancelamento`.

### Detalhar — `GET /consultas/{id}`

Endpoint apontado pelo header `Location` devolvido no agendamento.

### Cancelar — `DELETE /consultas`

Recebe a consulta e o motivo no corpo e devolve `204 No Content`.

```bash
curl -i -X DELETE http://localhost:8080/consultas \
  -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"idConsulta":1,"motivo":"PACIENTE_DESISTIU"}'
```

O motivo é obrigatório e limitado ao enum `MotivoCancelamento`:
`PACIENTE_DESISTIU`, `MEDICO_CANCELOU`, `OUTROS`.

## Regras de negócio do agendamento

Cada regra vive em sua própria classe, implementando
`ValidadorAgendamentoDeConsulta`. Todas são injetadas em `AgendaDeConsultas`
como uma `List<ValidadorAgendamentoDeConsulta>` — o controller não conhece
nenhuma regra, e incluir uma nova não exige alterar o serviço.

| Regra | Classe |
|---|---|
| Funcionamento de segunda a sábado, das 07:00 às 19:00 | `ValidadorHorarioFuncionamentoClinica` |
| Antecedência mínima de 30 minutos | `ValidadorAntecedenciaMinimaAgendamento` |
| Paciente inativo não agenda | `ValidadorPacienteAtivo` |
| Médico inativo não agenda | `ValidadorMedicoAtivo` |
| Um paciente, uma consulta por dia | `ValidadorPacienteSemOutraConsultaNoDia` |
| Um médico não atende dois pacientes no mesmo horário | `ValidadorMedicoSemOutraConsultaNoMesmoHorario` |

Duas regras não são validações e por isso ficam no serviço `AgendaDeConsultas`:
o **sorteio do médico** quando ele não é informado e a **antecedência mínima de
24 horas para o cancelamento**.

A **duração fixa de 1 hora** está no domínio, em `Consulta.DURACAO`, e é usada
pelas duas regras que dependem dela: o horário de funcionamento (o último
início possível é 18:00, para a consulta terminar às 19:00) e o conflito de
agenda do médico (qualquer sobreposição na janela de uma hora é recusada, não
apenas o horário idêntico).

Consultas canceladas deixam de ocupar a agenda: não contam para o limite diário
do paciente nem bloqueiam o horário do médico.

## Tratamento de erros

| Situação | Status | Corpo |
|---|---|---|
| Violação de regra de negócio | `400` | `{"mensagem":"..."}` |
| Validação de campo | `400` | `[{"campo":"...","mensagem":"..."}]` |
| Id inexistente | `404` | `{"mensagem":"..."}` |
| Sem token / token inválido | `401` | `{"mensagem":"..."}` |
| Login ou senha incorretos | `401` | `{"mensagem":"..."}` |

Nenhuma resposta expõe stack trace. O tratamento fica centralizado em
`TratadorDeErros`, exceto o `401`, que precisa ser emitido pelo filtro de
segurança e pelo entry point porque eles rodam antes do `DispatcherServlet`.

## Migrations

| Arquivo | Conteúdo |
|---|---|
| `V1__create-table-medicos.sql` | tabela `medicos` |
| `V2__create-table-pacientes.sql` | tabela `pacientes` |
| `V3__create-table-usuarios.sql` | tabela `usuarios` + usuário de teste |
| `V4__create-table-consultas.sql` | tabela `consultas` (FKs para médico e paciente, `data`, `motivo_cancelamento`) |
| `V5__insert-dados-para-teste.sql` | médicos e pacientes de exemplo |

## Testes

```bash
./mvnw test
```

Testes unitários das regras de horário de funcionamento e de antecedência
mínima, sem necessidade de banco.

## Deploy no Render

1. **Suba o repositório no GitHub** (o Render lê o código de lá).

2. **Crie o banco**: _New_ → _Postgres_. Escolha uma região (por exemplo
   `Oregon`) e **anote qual é** — o Web Service precisa ficar na mesma.
   Depois de criado, copie da aba _Info_ o host, o nome do banco, o usuário e
   a senha.

3. **Crie o Web Service**: _New_ → _Web Service_ → conecte o repositório.
   Em _Language_ escolha **Docker** (o `Dockerfile` da raiz é usado para o
   build) e selecione a **mesma região do banco**.

4. **Configure as variáveis de ambiente** do Web Service:

   | Variável | Valor |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://<host-interno>:5432/<nome-do-banco>` |
   | `DB_USER` | usuário do banco |
   | `DB_PASSWORD` | senha do banco |
   | `JWT_SECRET` | um segredo próprio |

   Use o **host interno** do banco (_Internal Database URL_), que só funciona
   se os dois serviços estiverem na mesma região. Note que o Render entrega a
   URL no formato `postgres://usuario:senha@host/banco`; é preciso reescrevê-la
   no formato JDBC acima, sem usuário e senha embutidos.

   Não defina `PORT`: o Render injeta essa variável e a aplicação já a respeita.

5. **Deploy**. No primeiro start o Flyway cria o schema e grava o usuário de
   teste. Valide com:

   ```bash
   curl -s -X POST https://<seu-servico>.onrender.com/login \
     -H "Content-Type: application/json" \
     -d '{"login":"professor@medpro.com","senha":"123456"}'
   ```

No plano gratuito o serviço hiberna após um período sem acesso; a primeira
requisição depois disso pode levar algumas dezenas de segundos.
