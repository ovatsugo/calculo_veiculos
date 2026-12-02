# Bônus — Banco de dados e interface gráfica

Este documento descreve os dois bônus opcionais: **banco de dados relacional (JDBC)** e **interface gráfica** integrada a cadastro, consulta, locação e devolução.

## 1. Visão geral da arquitetura

```text
 Navegador (web/)                Java (src/)                                   Banco (database/)
┌──────────────────┐  HTTP/JSON  ┌───────────────┐   ┌──────────────────┐   ┌─────────────────────┐
│ index.html       │ ──────────▶ │ web.          │──▶│ services.        │──▶│ persistence.*DAO     │
│ css/style.css    │ ◀────────── │ ServidorWeb   │   │ SistemaLocadora  │   │ (JDBC)               │
│ js/app.js        │             │ (JDK HttpServer)  │  (fachada)       │   │        │             │
└──────────────────┘             └───────────────┘   └────────┬─────────┘   │        ▼             │
                                                              │             │ H2: locadora.mv.db   │
                                       usa os serviços do grupo ▼             └─────────────────────┘
                     CadastroVeiculos · CadastroClientes · ConsultaVeiculos
                     RegistroLocacoes · DevolucaoVeiculos · ConsultaLocacoes
                     entities (Veiculo, Carro, Moto, Locavel, Cliente, Locacao)
```

- **Nenhuma regra de negócio foi duplicada.** A tela só exibe dados e envia ações. Validações (placa duplicada, CPF, dias, disponibilidade) e o cálculo polimórfico continuam nas classes do grupo.
- **Sem bibliotecas além do driver H2.** O servidor HTTP é o `com.sun.net.httpserver`, que já vem no JDK. O JSON é feito pela classe `web.Json`. O front-end usa HTML, CSS e JavaScript puros, sem CDN, então funciona sem internet.
- O menu de console original (`application.Main`) continua funcionando, só em memória.

## 2. Banco de dados

- **SGBD:** H2 Database 2.3.232, modo embutido (arquivo `database/locadora.mv.db`, criado na primeira execução).
- **Driver:** `lib/h2-2.3.232.jar` (único arquivo, sem outras dependências).
- **Esquema:** `database/schema.sql`, executado automaticamente pela classe `persistence.ConexaoBanco` (usa `CREATE TABLE IF NOT EXISTS`, então não apaga dados).
- **Trocar de banco:** `-Ddb.url=... -Ddb.usuario=... -Ddb.senha=...` na execução (o SQL é padrão).

### Modelo relacional

| Tabela | Colunas | Restrições |
|---|---|---|
| `cliente` | `id`, `nome`, `cpf` | PK `id`; `cpf` UNIQUE (RF02) |
| `veiculo` | `placa`, `tipo`, `modelo`, `valor_diaria`, `disponivel` | PK `placa` (RF01); `tipo` IN ('CARRO','MOTO'); `valor_diaria` > 0 |
| `locacao` | `id`, `cliente_id`, `veiculo_placa`, `dias`, `valor_total`, `ativa`, `data_retirada`, `data_devolucao` | PK autoincremento; FK para `cliente` e `veiculo`; `dias` > 0 |

**Herança no banco:** `Carro` e `Moto` ficam na mesma tabela `veiculo` (*single table inheritance*). A coluna `tipo` indica qual subclasse o `VeiculoDAO` deve instanciar ao ler. Depois do carregamento, `calcularValorLocacao` volta a funcionar por polimorfismo normalmente.

### Como a persistência funciona

1. Ao iniciar, `SistemaLocadora` lê as três tabelas e reconstrói os serviços em memória (`CadastroClientes.restaurar`, `CadastroVeiculos.cadastrar`, `RegistroLocacoes.restaurar`).
2. Em cada operação, a regra de negócio é executada primeiro pelos serviços do grupo. Só se ela passar, a gravação é feita no banco **em transação** (`commit`/`rollback`).
3. Se o banco falhar, a transação é desfeita e a memória é recarregada do banco, para que os dois nunca fiquem diferentes.

### Alterações nas classes existentes (apenas acréscimos)

| Classe | Acréscimo | Motivo |
|---|---|---|
| `Locacao` | `id`, `dataRetirada`, `dataDevolucao`, `getDataPrevistaDevolucao()` e construtor de restauração | Identificar a linha no banco e mostrar datas na tela. O construtor original continua igual. |
| `CadastroClientes` | `restaurar(Cliente)` | Recolocar clientes do banco mantendo o mesmo ID e ajustando `proximoId` |
| `RegistroLocacoes` | `restaurar(Locacao)` | Recolocar locações do banco sem repetir a checagem de disponibilidade |

## 3. Interface gráfica

| Tela | Requisitos | O que faz |
|---|---|---|
| Painel | — | Indicadores (frota, disponíveis, locações ativas, receita), ocupação da frota e últimas locações |
| Frota | RF01, RF03 | Cadastro de carro/moto, busca por placa ou modelo, filtros por disponibilidade e tipo |
| Clientes | RF02 | Cadastro com máscara de CPF; mostra ID gerado, locações e total gasto |
| Nova locação | RF04, RF05 | Passo a passo: cliente → veículo disponível → dias, com o valor calculado pelo Java em tempo real |
| Devolução | RF06 | Devolução pela placa ou pela lista de locações ativas, com confirmação |
| Locações | RF07 | Lista com valor, datas e situação (Ativa / Encerrada / Atrasada), com filtros |
| Simulador | RF05 | Mostra qual método foi chamado (`Carro.calcularValorLocacao` ou `Moto.calcularValorLocacao`) e uma tabela de preços por dias |

Também tem tema claro/escuro, layout responsivo (celular) e mensagens de erro vindas das exceções `RegraNegocioException`.

## 4. API (usada pelo front-end)

| Método | Rota | Corpo / parâmetros | Serviço chamado |
|---|---|---|---|
| GET | `/api/resumo` | — | consultas |
| GET | `/api/veiculos` | `?filtro=disponiveis` (opcional) | `ConsultaVeiculos.listar` / `listarDisponiveis` |
| GET | `/api/veiculos/{placa}` | — | `ConsultaVeiculos.buscarPorPlaca` |
| POST | `/api/veiculos` | `{tipo, placa, modelo, valorDiaria}` | `CadastroVeiculos.cadastrarCarro` / `cadastrarMoto` |
| GET | `/api/clientes` | — | `CadastroClientes.listar` |
| POST | `/api/clientes` | `{nome, cpf}` | `CadastroClientes.cadastrar` |
| GET | `/api/locacoes` | `?situacao=ativas\|encerradas` | `ConsultaLocacoes` |
| POST | `/api/locacoes` | `{idCliente, placa, dias}` | `RegistroLocacoes.registrarLocacao` |
| POST | `/api/devolucoes` | `{placa}` | `DevolucaoVeiculos.devolver` |
| GET | `/api/simulacao` | `?placa=...&dias=...` | `Locavel.calcularValorLocacao` |
| POST | `/api/exemplo` | — | carrega dados fictícios |

Erros de regra de negócio retornam HTTP 400 com `{"erro": "mensagem da RegraNegocioException"}`.

## 5. Verificações realizadas

| Cenário | Resultado observado |
|---|---|
| Cadastrar moto pela tela (NOV4A11, R$ 100) | Cadastro aceito e gravado |
| Repetir a placa NOV4A11 | Recusado: "Já existe veículo cadastrado com a placa NOV4A11." |
| Carro R$ 100 × 2 dias | R$ 240,00 |
| Moto R$ 100 × 7 dias | R$ 630,00 |
| Locar veículo já locado | Recusado: "Veículo: ABC1D23 indisponível para locação." |
| Locação com 0 dias | Recusado: "A quantidade de dias deve ser maior que zero." |
| Devolver locação ativa | Locação encerrada e veículo disponível de novo |
| Devolver de novo a mesma placa | Recusado: "Não foi encontrado uma locação ativa para esta placa ..." |
| Fechar e abrir o `MainWeb` | Clientes, veículos, locações e disponibilidade recuperados do banco |
