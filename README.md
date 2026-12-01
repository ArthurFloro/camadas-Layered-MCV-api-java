# CRUD de Clientes — Comparativo de Arquiteturas com Spring Boot

Este repositório apresenta a implementação de um mesmo domínio de negócio (**Cadastro de Clientes**) utilizando os principais padrões arquiteturais do ecossistema Java com Spring Boot. O objetivo é comparar na prática organização de código, testabilidade, isolamento de domínio e acoplamento ao framework.

## Roadmap de Arquiteturas

- [x] **01. Arquitetura em Camadas (Layered / MVC)** *(versão atual)*
- [ ] **02. Arquitetura Hexagonal (Ports & Adapters)**
- [ ] **03. Clean Architecture**
- [ ] **04. Monólito Modular (Vertical Slice / Spring Modulith)**
- [ ] **05. Microsserviços e Arquitetura Orientada a Eventos (EDA)**

---

## Stack Tecnológica

* **Java 21**
* **Spring Boot 3.4+**
* **Spring Web** (API REST)
* **Spring Data JPA** (Persistência)
* **Bean Validation** (Validação de contratos de entrada)
* **H2 Database** (Banco de dados relacional em memória)
* **Maven** (Gerenciamento de dependências e build)

---

## Escopo Funcional e Regras de Negócio

* **Atributos do Cliente:** `id`, `nome`, `email`, `cpf` (11 dígitos numéricos) e `dataCadastro` (preenchida automaticamente na criação).
* **Operações:** Criação, consulta por ID, listagem completa, atualização e remoção.
* **Integridade:** Não é permitido cadastrar ou atualizar um cliente utilizando um `email` ou `cpf` já associado a outro registro.
* **Tratamento de Erros:** Padronizado com `@RestControllerAdvice` utilizando o formato **Problem Details (RFC 9457)**.

---

## Arquitetura 01: Camadas (Layered / MVC)

Nesta etapa, o projeto segue a divisão clássica por responsabilidade técnica, com fluxo unidirecional de dependências (`Controller` → `Service` → `Repository`):

```text
src/main/java/com/exemplo/clientes
├── controller       # Endpoints REST e códigos de status HTTP
├── dto              # Contratos de entrada/saída (Java Records) e validações
├── exception        # Exceções de domínio e GlobalExceptionHandler
├── model            # Entidade JPA mapeada para o banco relacional
├── repository       # Interface Spring Data JPA
└── service          # Regras de negócio e controle transacional (@Transactional)
```

### Características desta abordagem
* **Vantagens:** Baixa curva de aprendizado, poucos arquivos e entrega rápida para CRUDs simples.
* **Trade-offs:** A camada de negócio (`ClienteService`) depende diretamente do Spring Data e do controle transacional do framework, enquanto a entidade `Cliente` acumula responsabilidade de domínio e mapeamento relacional (`@Entity`).

---

## Como Executar

### Pré-requisitos
* JDK 21 ou superior
* Maven 3.9+ (ou utilize o wrapper `./mvnw` incluído no projeto)

### Passos
1. Clone o repositório:
   ```bash
   git clone [https://github.com/seu-usuario/crud-clientes-arquiteturas.git](https://github.com/seu-usuario/crud-clientes-arquiteturas.git)
   cd crud-clientes-arquiteturas
   ```

2. Execute a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```

3. A API estará disponível em `http://localhost:8080/api/clientes`.

### Console do Banco H2
Com a aplicação em execução, acesse `http://localhost:8080/h2-console` utilizando as configurações padrão do `application.properties`:
* **JDBC URL:** `jdbc:h2:mem:testdb` *(ou a URL configurada no seu `application.properties`)*
* **User Name:** `sa`
* **Password:** *(em branco)*

---

## Documentação da API

| Método | Endpoint | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/clientes` | Cadastra um novo cliente | `201 Created` |
| `GET` | `/api/clientes` | Lista todos os clientes cadastrados | `200 OK` |
| `GET` | `/api/clientes/{id}` | Busca um cliente pelo ID | `200 OK` |
| `PUT` | `/api/clientes/{id}` | Atualiza os dados de um cliente | `200 OK` |
| `DELETE` | `/api/clientes/{id}` | Remove um cliente pelo ID | `204 No Content` |

### Exemplos de Requisição

**Criar cliente (`POST /api/clientes`)**
```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Ana Silva",
    "email": "ana.silva@email.com",
    "cpf": "12345678901"
  }'
```

**Resposta (`201 Created`)**
```json
{
  "id": 1,
  "nome": "Ana Silva",
  "email": "ana.silva@email.com",
  "cpf": "12345678901",
  "dataCadastro": "2026-12-01T11:00:00"
}
```
