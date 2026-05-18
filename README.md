# Gestor de Portfólio de Projetos


## Tecnologias utilizadas

| Java 17 
| Spring Boot 3.5(Web, Data JPA, Security, Validation) 
| PostgreSQL 
| JPA + Hibernate 
| Swagger UI 
| JUnit 5  

---

## Como executar

### 1. Criar o banco de dados no PostgreSQL

CREATE DATABASE portfolio_db
    WITH
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'Portuguese_Brazil.1252'
    LC_CTYPE = 'Portuguese_Brazil.1252'
    LOCALE_PROVIDER = 'libc'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1
    IS_TEMPLATE = False;

### 2. Criar as tabelas no banco de dados

CREATE TABLE IF NOT EXISTS membros_externos (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(255) NOT NULL,
    atribuicao  VARCHAR(50)  NOT NULL
);
CREATE TABLE IF NOT EXISTS projetos (
    id                      BIGSERIAL PRIMARY KEY,
    nome                    VARCHAR(255) NOT NULL,
    data_inicio             DATE NOT NULL,
    data_previsao_termino   DATE NOT NULL,
    data_termino_real       DATE,
    orcamento_total         NUMERIC(19, 2) NOT NULL,
    descricao               TEXT,
    id_membro_gerente       BIGINT NOT NULL,
    status                  VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS alocacoes_projeto (
    id          BIGSERIAL PRIMARY KEY,
    projeto_id  BIGINT NOT NULL,
    id_membro   BIGINT NOT NULL,
    CONSTRAINT fk_alocacao_projeto
        FOREIGN KEY (projeto_id) REFERENCES projetos(id) ON DELETE CASCADE,
    CONSTRAINT uk_alocacao_projeto_membro
        UNIQUE (projeto_id, id_membro)
);
CREATE INDEX IF NOT EXISTS idx_alocacoes_membro ON alocacoes_projeto(id_membro);
CREATE INDEX IF NOT EXISTS idx_projetos_status ON projetos(status);

### 3. Rodar a aplicação

```bash
mvn spring-boot:run
```


## Exemplos de uso

### Criar projeto

```http
POST /api/projetos
Content-Type: application/json
Authorization: Basic admin admin123

{
  "nome": "Portal do Cliente",
  "dataInicio": "2026-01-01",
  "dataPrevisaoTermino": "2026-04-01",
  "orcamentoTotal": 150000.00,
  "descricao": "Novo portal de autoatendimento",
  "idMembroGerente": 1,
  "idsMembros": [2, 3]
}
```

### Avançar status

```http
PUT /api/projetos/1/status
Content-Type: application/json

{ "novoStatus": "ANALISE_REALIZADA" }
```

### Alocar membro

```http
POST /api/projetos/1/membros
Content-Type: application/json

{ "idMembro": 4 }
```

---

## Testes

```bash
mvn test
```

