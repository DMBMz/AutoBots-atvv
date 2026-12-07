# Diagramas de Arquitetura — AutoBots ATVV

## 1. Arquitetura Distribuída de Microsserviços

```mermaid
flowchart LR
    EXT["Sistemas Parceiros (CIOs / CEOs Toyota & Volkswagen)"]

    subgraph AUTH["Autenticação Centralizada & Core"]
        AM["automanager :8080\nSpring Boot + JPA/H2 + HATEOAS\nEmissor JWT (HS512 + roles)"]
    end

    subgraph APIS["Microsserviços RESTful Protegidos com JWT"]
        C["api-clientes :8081\nClientes por Empresa"]
        F["api-funcionarios :8082\nFuncionários por Empresa"]
        CAT["api-catalogo :8083\nServiços e Mercadorias Disponíveis"]
        V["api-vendas :8084\nServiços e Peças Vendidas por Período"]
        VE["api-veiculos :8085\nVeículos Atendidos por Empresa"]
    end

    EXT -->|"1. POST /login"| AM
    AM -->|"2. Bearer JWT (sub + roles)"| EXT

    EXT -->|"GET /clientes/..."| C
    EXT -->|"GET /funcionarios/..."| F
    EXT -->|"GET /catalogo/..."| CAT
    EXT -->|"GET /vendas/..."| V
    EXT -->|"GET /veiculos/..."| VE

    C -->|"HTTP + Bearer JWT"| AM
    F -->|"HTTP + Bearer JWT"| AM
    CAT -->|"HTTP + Bearer JWT"| AM
    V -->|"HTTP + Bearer JWT"| AM
    VE -->|"HTTP + Bearer JWT"| AM

    V -.->|"Enriquecimento de estoque atual"| CAT
    VE -.->|"Enriquecimento do proprietário"| C
```

---

## 2. Sequência de Autenticação e Comunicação Inter-Microsserviços (JWT Stateless)

```mermaid
sequenceDiagram
    participant Parceiro as Sistema Parceiro (Toyota / VW)
    participant Auto as automanager (:8080)
    participant Vendas as api-vendas (:8084)
    participant Cat as api-catalogo (:8083)

    Parceiro->>Auto: POST /login {nomeUsuario: "admin", senha: "123456"}
    Auto-->>Parceiro: 200 OK + Authorization: Bearer <JWT com roles>

    Parceiro->>Vendas: GET /vendas/empresa/1?inicio=2026-01-01&fim=2026-06-30<br/>Authorization: Bearer <JWT>
    Note over Vendas: Filtro Autorizador valida assinatura HS512,<br/>expiração e extrai roles (ADMIN / GERENTE)
    Vendas->>Auto: GET /empresa/1 (Authorization: Bearer <JWT>)
    Auto-->>Vendas: 302 FOUND (Dados completos da empresa + vendas)

    Vendas->>Cat: GET /catalogo/empresa/1/mercadorias (Authorization: Bearer <JWT>)
    Note over Cat: Filtro Autorizador valida o mesmo JWT
    Cat->>Auto: GET /empresa/1 (Authorization: Bearer <JWT>)
    Auto-->>Cat: 302 FOUND (Mercadorias da empresa)
    Cat-->>Vendas: 200 OK (Mercadorias disponíveis em estoque)

    Vendas-->>Parceiro: 200 OK (Relatório de serviços e peças vendidas no período)
```

---

## 3. Enriquecimento de Veículos Atendidos (`api-veiculos` ↔ `api-clientes`)

```mermaid
sequenceDiagram
    participant Parceiro as Sistema Parceiro (Toyota / VW)
    participant Veic as api-veiculos (:8085)
    participant Auto as automanager (:8080)
    participant Cli as api-clientes (:8081)

    Parceiro->>Veic: GET /veiculos/empresa/1 (Authorization: Bearer <JWT>)
    Veic->>Auto: GET /empresa/1 (Authorization: Bearer <JWT>)
    Auto-->>Veic: 302 FOUND (Vendas e veículos atendidos)
    Veic->>Cli: GET /clientes/empresa/1 (Authorization: Bearer <JWT>)
    Cli->>Auto: GET /empresa/1 (Authorization: Bearer <JWT>)
    Auto-->>Cli: 302 FOUND (Usuários da empresa)
    Cli-->>Veic: 200 OK (Clientes com documentos, telefones, emails, endereço)
    Veic-->>Parceiro: 200 OK (Veículos atendidos + histórico + proprietário completo)
```
