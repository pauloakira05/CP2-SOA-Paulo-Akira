# API de Salas de Reunião

**Aluno:** Paulo Akira
**RM:** 556840

CP2 — Arquitetura SOA — Construção de uma API REST em Java/Spring Boot para gestão de salas de reunião corporativas e suas reservas.

## Descrição

Serviço backend que expõe endpoints REST para cadastrar, consultar, atualizar e remover salas, além de criar e cancelar reservas. Todas as rotas (exceto login) ficam protegidas por JWT. A API foi desenhada em camadas SOA clássicas (controller, service, repository, dto, model) com autenticação stateless e cache no serviço de salas.

## Tecnologias

- Java 17
- Spring Boot 3.3.5
- Spring Security
- Spring Data JPA
- Spring Cache (Caffeine implícito via starter)
- Bean Validation
- H2 (banco em memória)
- com.auth0 java-jwt 4.4
- Springdoc OpenAPI 2.6
- JUnit 5 + Mockito
- Maven

## Arquitetura SOA

```
br.com.fiap.salareuniao
 ├── controller   -> camada de entrada (REST)
 ├── service      -> regras de negócio
 ├── repository   -> acesso a dados (Spring Data JPA)
 ├── dto          -> objetos de transporte
 ├── model        -> entidades JPA
 ├── config       -> configurações (Swagger)
 ├── security     -> token + filtros + configuração
 └── exception    -> exceções de domínio + handler global
```

Decisões:
- **Baixo acoplamento**: controllers não conhecem JPA; services não conhecem HTTP.
- **Alta coesão**: cada classe tem uma única responsabilidade.
- **Separação de responsabilidades**: validações de schema ficam nos DTOs (`@Valid`), regras de negócio nos services (`ServicoReserva.validarIntervalo`), persistência nos repositórios.

## Diferenciais Implementados

| Diferencial | Onde |
|-------------|------|
| Cache (Spring Cache) | `ServicoSala` com `@Cacheable` em consulta paginada e por id |
| Tratamento global de exceções | `ManipuladorErros` com payload customizado em pt-br |
| Filtros de busca | `ControladorSala` (nome, capacidade mínima) e `ControladorReserva` (idSala, situação, intervalo) |

Bônus: paginação em ambos os listamentos via `Pageable`.

## Como Executar

### Pré-requisitos

- JDK 17+ (o projeto usa `--release 17`)
- O Maven Wrapper (`./mvnw`) já vem incluído — não é preciso instalar Maven

### Comandos

```bash
# build + testes
./mvnw clean test

# rodar a aplicação
./mvnw spring-boot:run

# empacotar e executar
./mvnw -DskipTests package
java -jar target/sala-reuniao-api-1.0.0.jar
```

> No Windows, use `mvnw.cmd` no lugar de `./mvnw`. Se preferir, um Maven 3.9+ global também funciona.

A API sobe em `http://localhost:8080`.

## Usuários padrão (login)

| Usuário | Senha | Papel |
|---------|-------|-------|
| akira | fiap123 | OPERADOR |
| admin | admin | ADMIN |

## Endpoints

### Autenticação
| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| POST | `/autenticacao/entrar` | login + JWT | Não |

### Salas
| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| GET | `/salas?nome=&capacidadeMinima=&page=&size=` | listar (filtros + paginação) | Sim |
| GET | `/salas/{id}` | obter por id | Sim |
| POST | `/salas` | cadastrar | Sim |
| PUT | `/salas/{id}` | atualizar | Sim |
| DELETE | `/salas/{id}` | remover | Sim |

### Reservas
| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| GET | `/reservas?idSala=&situacao=&de=&ate=` | listar (filtros + paginação) | Sim |
| POST | `/reservas` | cadastrar | Sim |
| DELETE | `/reservas/{id}` | cancelar (lógico) | Sim |

## Documentação e Console

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Console H2: `http://localhost:8080/h2-console` (URL: `jdbc:h2:mem:reunioes`, user `root`, senha `root`)

## Exemplos de Requisição (Postman/Insomnia)

### 1. Login

```http
POST http://localhost:8080/autenticacao/entrar
Content-Type: application/json

{
  "usuario": "akira",
  "senha": "fiap123"
}
```

Resposta:
```json
{
  "token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEm": "2026-04-29T01:00:00"
}
```

### 2. Cadastrar sala

```http
POST http://localhost:8080/salas
Authorization: Bearer {token}
Content-Type: application/json

{
  "nome": "Sala Akira",
  "capacidade": 12,
  "localizacao": "Bloco B - Sala 201"
}
```

### 3. Filtrar salas por nome e capacidade

```http
GET http://localhost:8080/salas?nome=akira&capacidadeMinima=8&page=0&size=5
Authorization: Bearer {token}
```

### 4. Criar reserva

```http
POST http://localhost:8080/reservas
Authorization: Bearer {token}
Content-Type: application/json

{
  "idSala": 1,
  "inicio": "2030-07-10T14:00:00",
  "fim": "2030-07-10T15:00:00",
  "responsavel": "Paulo Akira"
}
```

Resposta `201 Created`:
```json
{
  "id": 1,
  "idSala": 1,
  "nomeSala": "Sala Akira",
  "inicio": "2030-07-10T14:00:00",
  "fim": "2030-07-10T15:00:00",
  "responsavel": "Paulo Akira",
  "situacao": "ATIVA"
}
```

Conflito `409`:
```json
{
  "instante": "2026-04-28T22:30:00",
  "status": 409,
  "titulo": "conflito de reserva",
  "detalhe": "já existe reserva ativa no intervalo informado"
}
```

### 5. Cancelar reserva

```http
DELETE http://localhost:8080/reservas/1
Authorization: Bearer {token}
```

## Regras de Negócio

- Uma reserva só é considerada ATIVA enquanto não for cancelada.
- Duas reservas conflitam se compartilham qualquer instante e ambas estão ATIVAS.
- A duração mínima de uma reserva é de 15 minutos.
- O fim da reserva precisa ser posterior ao início.
- Cancelamento é lógico (a reserva não é apagada, apenas marcada como CANCELADA).

## Testes

Cobrem o `ServicoReserva` (criação com e sem choque, cancelamento, intervalo invertido, duração curta, sala inexistente, criação depois de cancelamento) e o `ServicoSala` (cadastro, atualizar/remover ausentes).

```bash
./mvnw test
```
