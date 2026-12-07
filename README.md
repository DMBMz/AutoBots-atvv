# AutoBots — ATVV (Arquitetura de Microsserviços RESTful com JWT)

Implementação completa da **Atividade Prática ATVV** (Professor Dr. Eng. Gerson Penha), evoluindo o ecossistema **Automanager** (ATVI → ATVII → ATVIII → ATVIV) para uma **arquitetura distribuída de microsserviços independentes**, protegidos por **autenticação e autorização via JWT**, permitindo que os grupos **Toyota** e **Volkswagen** consumam informações em tempo real de suas unidades.

---

## 1. Arquitetura dos Microsserviços

Cada API foi implementada como um **microsserviço Spring Boot independente** em sua própria porta HTTP, comunicando-se via REST (`RestTemplate`) com propagação do token `Authorization: Bearer <JWT>`:

| Microsserviço | Porta | Responsabilidade | Comunicação HTTP |
| :--- | :---: | :--- | :--- |
| **`automanager`** | `8080` | Sistema principal (Core, H2, CRUD, HATEOAS, RBAC Tabela 1 e **Emissor JWT** com `sub` + `roles`) | Fonte de dados principal + `/login` |
| **`api-clientes`** | `8081` | Lista todos os **clientes cadastrados por empresa (loja)** com informações completas (documentos, telefones, emails, endereço, veículos) | Consome `automanager:8080` |
| **`api-funcionarios`** | `8082` | Lista todos os **funcionários cadastrados por empresa (loja)** com informações completas (documentos, perfis, telefones, emails, endereço) | Consome `automanager:8080` |
| **`api-catalogo`** | `8083` | Lista **serviços e mercadorias disponíveis para venda por empresa (loja)** com informações completas (data de cadastro, fabricação, validade, nome, descrição, quantidade, valor) | Consome `automanager:8080` |
| **`api-vendas`** | `8084` | Lista **todos os serviços e peças vendidas por empresa para um determinado período** (`inicio` e `fim`), com resumo financeiro | Consome `automanager:8080` e enriquece via **`api-catalogo:8083`** (com fallback resiliente) |
| **`api-veiculos`** | `8085` | Lista **todos os veículos atendidos por empresa (loja)**, com placa, modelo, tipo, histórico de atendimentos e proprietário completo | Consome `automanager:8080` e enriquece via **`api-clientes:8081`** (com fallback resiliente) |

Consulte os diagramas completos de arquitetura e sequência em [diagrama.md](diagrama.md).

---

## 2. Segurança: Autenticação e Autorização JWT (Stateless)

* **Login centralizado:** `POST http://localhost:8080/login` valida usuário/senha com BCrypt e emite um **JWT assinado com HS512** contendo `sub` (usuário), `roles` (perfis/autoridades), `iat` e `exp` (24 horas).
* **Validação independente em cada microsserviço:** Todas as 5 APIs (`8081`–`8085`) possuem `Seguranca` (`SessionCreationPolicy.STATELESS`) e filtro `Autorizador`, que valida a assinatura e expiração do token e extrai as `roles` diretamente das claims do JWT.
* **Autorização:**
  * Sem token ou token inválido/expirado → **`401 Unauthorized`**
  * Perfil sem permissão corporativa (`CLIENTE`, `VENDEDOR`) → **`403 Forbidden`**
  * Perfis autorizados (`ADMINISTRADOR`, `GERENTE`) → **`200 OK`**

### Credenciais Pré-Cadastradas (Carga Inicial H2)

O `automanager` inicia com **2 empresas** cadastradas (**Empresa 1: Toyota SP** e **Empresa 2: Volkswagen RJ**) e os seguintes usuários (todos com senha padrão **`123456`**):

| Usuário | Senha | Perfil | Empresa | Acesso às APIs Corporativas (8081–8085) |
| :--- | :---: | :--- | :--- | :---: |
| `admin` | `123456` | `ADMINISTRADOR` | Empresa 1 (Toyota) | Permitido |
| `gerente` | `123456` | `GERENTE` | Empresa 1 (Toyota) | Permitido |
| `vendedor` | `123456` | `VENDEDOR` | Empresa 1 (Toyota) | Bloqueado (`403`) |
| `cliente` | `123456` | `CLIENTE` | Empresa 1 (Toyota) | Bloqueado (`403`) |
| `cliente2` | `123456` | `CLIENTE` | Empresa 1 (Toyota) | Bloqueado (`403`) |
| `gerentevw` | `123456` | `GERENTE` | Empresa 2 (Volkswagen) | Permitido |
| `vendedorvw` | `123456` | `VENDEDOR` | Empresa 2 (Volkswagen) | Bloqueado (`403`) |
| `clientevw` | `123456` | `CLIENTE` | Empresa 2 (Volkswagen) | Bloqueado (`403`) |

---

## 3. Endpoints das APIs (Microsserviços)

### Autenticação (`automanager` — `:8080`)
* `POST http://localhost:8080/login` — Autentica e retorna o JWT no cabeçalho `Authorization` e no JSON `{"token": "...", "tipo": "Bearer"}`.

### 1. API de Clientes (`api-clientes` — `:8081`)
* `GET http://localhost:8081/clientes/empresa/{empresaId}` — Lista completa de clientes de uma empresa.
* `GET http://localhost:8081/clientes/empresas` — Lista completa de clientes agrupados por todas as empresas.

### 2. API de Funcionários (`api-funcionarios` — `:8082`)
* `GET http://localhost:8082/funcionarios/empresa/{empresaId}` — Lista completa de funcionários de uma empresa (inclui perfis, documentos, telefones, emails, endereço).
* `GET http://localhost:8082/funcionarios/empresas` — Lista completa de funcionários agrupados por todas as empresas.

### 3. API de Catálogo (`api-catalogo` — `:8083`)
* `GET http://localhost:8083/catalogo/empresa/{empresaId}` — Serviços e mercadorias disponíveis (`quantidade > 0`) da empresa.
* `GET http://localhost:8083/catalogo/empresas` — Catálogo disponível agrupado por todas as empresas.
* `GET http://localhost:8083/catalogo/empresa/{empresaId}/servicos` — Apenas serviços da empresa.
* `GET http://localhost:8083/catalogo/empresa/{empresaId}/mercadorias` — Apenas mercadorias disponíveis em estoque da empresa.

### 4. API de Vendas por Período (`api-vendas` — `:8084`)
* `GET http://localhost:8084/vendas/empresa/{empresaId}?inicio=2026-01-01&fim=2026-06-30` — Serviços e peças vendidas pela empresa no período informado (datas opcionais no formato `yyyy-MM-dd`).
* `GET http://localhost:8084/vendas/empresas?inicio=2026-01-01&fim=2026-12-31` — Serviços e peças vendidas por todas as empresas no período.

### 5. API de Veículos Atendidos (`api-veiculos` — `:8085`)
* `GET http://localhost:8085/veiculos/empresa/{empresaId}` — Todos os veículos atendidos pela empresa (placa, modelo, tipo, proprietário e histórico de atendimentos).
* `GET http://localhost:8085/veiculos/empresas` — Todos os veículos atendidos agrupados por empresa.

---

## 4. Como Executar

### Requisitos
* Java 17 (JDK 17)
* Maven Wrapper já incluído em todos os 6 projetos (`mvnw` / `mvnw.cmd`)

### Opção A — Iniciar todos os 6 microsserviços de uma vez (Windows PowerShell)
```powershell
.\iniciar-servicos.ps1
```

### Opção B — Iniciar manualmente em terminais separados
```powershell
# Terminal 1 (obrigatório subir primeiro)
cd automanager && .\mvnw.cmd spring-boot:run

# Terminal 2
cd api-clientes && .\mvnw.cmd spring-boot:run

# Terminal 3
cd api-funcionarios && .\mvnw.cmd spring-boot:run

# Terminal 4
cd api-catalogo && .\mvnw.cmd spring-boot:run

# Terminal 5
cd api-vendas && .\mvnw.cmd spring-boot:run

# Terminal 6
cd api-veiculos && .\mvnw.cmd spring-boot:run
```

---

## 5. Exemplos de Requisições (`curl`)

### 1. Obter Token JWT
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"nomeUsuario":"admin","senha":"123456"}' | jq -r '.token')
```

### 2. Consultar Clientes da Toyota (Empresa 1)
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/clientes/empresa/1
```

### 3. Consultar Funcionários da Volkswagen (Empresa 2)
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8082/funcionarios/empresa/2
```

### 4. Consultar Serviços e Mercadorias Disponíveis da Toyota (Empresa 1)
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8083/catalogo/empresa/1
```

### 5. Consultar Serviços e Peças Vendidas pela Toyota no 1º Semestre de 2026
```bash
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8084/vendas/empresa/1?inicio=2026-01-01&fim=2026-06-30"
```

### 6. Consultar Veículos Atendidos pela Toyota (Empresa 1)
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8085/veiculos/empresa/1
```

---

## 6. Testes Automatizados

Todos os 6 microsserviços possuem suíte de testes automatizados (JUnit 5 + Spring Boot Test + MockMvc + MockRestServiceServer), validando autenticação JWT, bloqueio de acessos não autorizados (`401`/`403`), regras de filtragem e comunicação inter-microsserviços:

```powershell
# Em cada pasta de serviço:
.\mvnw.cmd test
```
