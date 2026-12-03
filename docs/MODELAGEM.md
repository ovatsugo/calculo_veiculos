# Modelagem do sistema

Este documento descreve o modelo realmente implementado no repositório, organizado nos pacotes entities, services, exceptions, application, persistence e web.

## Classes e responsabilidades

### Pacote `exceptions`
| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
|`RegraNegocioException` | Exceção personalizada (verificada) que representa a violação de uma regra do sistema | Construtor com a mensagem exibida ao usuário | Estende `Exception`; lançada por praticamente todas as classes |

### Pacote `entities`
| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
| `Locavel` (interface) | Contrato de cálculo do valor de uma locação | `calcularValorLocacao(int dias)` | Implementada por `Veiculo`; o método é sobrescrito em `Carro` e `Moto` |
| `Veiculo` (abstrata) | Dados do veículo e controle de disponibilidade | `placa` (final, normalizada em maiúsculas), `modelo`, `valorDiaria`, `disponivel`; `getTipo()` (abstrato), `marcarComoLocado()` (recusa se já estiver locado), `marcarComoDisponivel()`, `toString()` | Implementa `Locavel`; superclasse de `Carro` e `Moto` |
| `Carro` | Veículo cujo valor inclui taxa fixa | `taxaFixa` (R$ 40,00); `calcularValorLocacao(dias)`: diária × dias + taxa fixa | Herda de `Veiculo` |
| `Moto` | Veículo com desconto para locações longas | `diasParaDesconto` (7) e `desconto` (10%); `calcularValorLocacao(dias)`: diária × dias, com 10% de desconto a partir de 7 dias | Herda de `Veiculo` |
| `Cliente` | Dados do cliente | `id`, `nome`, `cpf` (normalizado para 11 dígitos por `normalizarCpf`) | Associado a `Locacao` |
| `Locacao` | Registro de uma locação com cliente, veículo, dias, valor e situação | `cliente`, `veiculo`, `dias`, `valorTotal`, `ativa`, `id`, `dataRetirada`, `dataDevolucao`; `encerrar()`, `getDataPrevistaDevolucao()`, `toString()` | Associada a um `Cliente` e a um `Veiculo`; no construtor chama `veiculo.calcularValorLocacao(dias)` |

### Pacote `services`
| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
| `CadastroVeiculos` | Cadastro de veículos sem placa duplicada (RF01) | Lista de veículos; `cadastrar`, `cadastrarCarro`, `cadastrarMoto`, `getVeiculos` | Cria `Carro` e `Moto`; fornece a lista a `ConsultaVeiculos` |
| `CadastroClientes` | Cadastro de clientes com id único e CPF sem duplicidade (RF02) | Lista de clientes e `proximoId`; `cadastrar`, `restaurar`, `buscarPorId`, `buscarPorCpf`, `listar` | Cria `Cliente`; usada por `RegistroLocacoes` |
| `ConsultaVeiculos` | Listagem e consulta de veículos (RF03) | `listar`, `listarDisponiveis`, `buscarPorPlaca`, `verificarDisponibilidade` | Usa a lista de `Veiculo` de `CadastroVeiculos` |
| `RegistroLocacoes` | Registro de locações (RF04) | Lista de locações; `registrarLocacao(idCliente, placa, dias)`, `restaurar`, `listar` | Usa `CadastroClientes` e `ConsultaVeiculos`; cria `Locacao`; chama `Veiculo.marcarComoLocado()` |
| `DevolucaoVeiculos` | Devolução e liberação do veículo (RF06) | `devolver(placa)` | Recebe a lista de `Locacao` de `RegistroLocacoes`; chama `Locacao.encerrar()` e `Veiculo.marcarComoDisponivel()` |
| `ConsultaLocacoes` | Consulta de locações com valor e situação (RF07) | `listarTodas`, `listarAtivas`, `listarEncerradas`, `gerarRelatorioLocacoes`, `gerarRelatorioAtivas`, `gerarRelatorioEncerradas` | Usa `RegistroLocacoes` |
| `SistemaLocadora` | Fachada usada pela interface gráfica: aplica as regras em memória e grava no banco em transação | `cadastrarVeiculo`, `cadastrarCliente`, `registrarLocacao`, `devolver`, `simular`, `carregarDadosExemplo`, consultas | Usa todos os serviços acima e os DAOs; `simular` usa `Locavel` |

### Pacote `application`
| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
| `Main` | Menu de console com os requisitos obrigatórios (dados em memória) | Opções 1 a 8 e 0; `opcaoRegistrarLocacao` (RF04), `opcaoSimularValor` (RF05), métodos de leitura `lerTexto`, `lerInteiro`, `lerDecimal` | Usa todos os serviços; em `opcaoSimularValor` trata o veículo como `Locavel` |
| `MenuConsultaLocacoes` | Submenu de consulta de locações | `exibir()`: todas, ativas, encerradas | Usa `ConsultaLocacoes` |
| `MainWeb` | Ponto de entrada do bônus (banco + interface web) | `main`, `abrirNavegador` | Usa `ConexaoBanco`, `SistemaLocadora` e `ServidorWeb` |

### Pacotes `persistence` e `web` (bônus)
| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
| `ConexaoBanco` | Abre a conexão JDBC com o H2 e cria as tabelas a partir de `database/schema.sql` | `getConexao()`, `close()` | Usada por `MainWeb` e `SistemaLocadora` |
| `ClienteDAO` | Acesso à tabela `cliente` | `inserir`, `listar` | Usa `Cliente` |
| `VeiculoDAO` | Acesso à tabela `veiculo`; a coluna `tipo` decide se é criado um `Carro` ou uma `Moto` | `inserir`, `atualizarDisponibilidade`, `listar` | Usa `Veiculo`, `Carro` e `Moto` |
| `LocacaoDAO` | Acesso à tabela `locacao` | `inserir`, `encerrar`, `listar` | Usa `Locacao`, `Cliente` e `Veiculo` |
| `Json` | Conversor JSON mínimo, sem bibliotecas externas | `escrever`, `ler`, `lerObjeto` | Usado pela API da interface web |
| `ServidorWeb` | Servidor HTTP da interface gráfica (`HttpServer` do JDK) | `iniciar()`, `parar()` | Usa `SistemaLocadora` e `Json` |

| Classe/interface | Papel | Atributos e métodos principais | Relacionamentos |
|---|---|---|---|
| `RegraNegocioException` | Exceção personalizada (verificada) que representa a violação de uma regra do sistema<br>**Responsável:** Nicoli Félix (@nicole-felix) | Construtor com a mensagem exibida ao usuário | Herança: estende `Exception`. Lançada por `Veiculo`, `Carro`, `Moto`, `Cliente`, `Locacao`, por todos os serviços, pelos DAOs, por `ConexaoBanco`, `SistemaLocadora` e `Json`; capturada em `Main`, `MenuConsultaLocacoes`, `MainWeb` e `ServidorWeb` |
| `Locavel` (interface) | Contrato de cálculo do valor de uma locação<br>**Responsável:** Nicoli Félix (@nicole-felix) | `calcularValorLocacao(int dias)` | Interface: implementada por `Veiculo`; o método é sobrescrito em `Carro` e `Moto`. Usada como tipo em `Main.opcaoSimularValor` e em `SistemaLocadora.simular` |
| `Veiculo` (abstrata) | Dados do veículo e controle de disponibilidade<br>**Responsável:** Nicoli Félix (@nicole-felix): classe base e validações. Laura da Rocha (@codedbylaura): `marcarComoLocado` e `marcarComoDisponivel` | `placa` (final, normalizada em maiúsculas), `modelo`, `valorDiaria`, `disponivel`; `getTipo()` (abstrato), `marcarComoLocado()` (recusa se já estiver locado), `marcarComoDisponivel()`, `toString()` | Interface: implementa `Locavel`. Herança: superclasse de `Carro` e `Moto`. Associação: referenciada por `Locacao`, `CadastroVeiculos`, `ConsultaVeiculos`, `VeiculoDAO` |
| `Carro` | Veículo cujo valor inclui taxa fixa<br>**Responsável:** Nicoli Félix (@nicole-felix): classe e estrutura. Laura da Rocha (@codedbylaura): cálculo do valor | `taxaFixa` (R$ 40,00); `getTipo()`; `calcularValorLocacao(dias)`: diária × dias + taxa fixa | Herança: estende `Veiculo`. Criada por `CadastroVeiculos` e `VeiculoDAO` |
| `Moto` | Veículo com desconto para locações longas<br>**Responsável:** Nicoli Félix (@nicole-felix): classe e estrutura. Laura da Rocha (@codedbylaura): cálculo do valor | `diasParaDesconto` (7) e `desconto` (10%); `getTipo()`; `calcularValorLocacao(dias)`: diária × dias, com 10% de desconto a partir de 7 dias | Herança: estende `Veiculo`. Criada por `CadastroVeiculos` e `VeiculoDAO` |
| `Cliente` | Dados do cliente<br>**Responsável:** Gustavo Bruno (@ovatsugo) | `id`, `nome`, `cpf`; `normalizarCpf` (remove pontuação e exige 11 dígitos), `setNome`, `toString()` | Associação: referenciado por `Locacao`. Criado por `CadastroClientes` e `ClienteDAO` |
| `Locacao` | Registro de uma locação com cliente, veículo, dias, valor e situação<br>**Responsável:** Laura da Rocha (@codedbylaura): construtor com validações, cálculo do valor e `toString`. Matheus Audiere (@mateusaudiere): identificador, datas de retirada e devolução, `encerrar`, `getDataPrevistaDevolucao` e construtor de recuperação do banco (RF06 e bônus) | `cliente`, `veiculo`, `dias`, `valorTotal`, `ativa`, `id`, `dataRetirada`, `dataDevolucao`; `encerrar()`, `getDataPrevistaDevolucao()`, `toString()` | Associação: tem um `Cliente` e um `Veiculo`. Dependência: no construtor chama `veiculo.calcularValorLocacao(dias)` (polimorfismo via `Locavel`). Criada por `RegistroLocacoes` e `LocacaoDAO`; encerrada por `DevolucaoVeiculos` |
| `CadastroVeiculos` | Cadastro de veículos sem placa duplicada (RF01)<br>**Responsável:** Nicoli Félix (@nicole-felix) | Lista de veículos; `cadastrar`, `cadastrarCarro`, `cadastrarMoto`, `getVeiculos` | Agregação: guarda uma lista de `Veiculo`. Cria `Carro` e `Moto`. Sua lista é compartilhada com `ConsultaVeiculos` |
| `CadastroClientes` | Cadastro de clientes com id único e CPF sem duplicidade (RF02)<br>**Responsável:** Gustavo Bruno (@ovatsugo). Método `restaurar` (carga do banco): Matheus Audiere (@mateusaudiere) | Lista de clientes e `proximoId`; `cadastrar`, `restaurar`, `buscarPorId`, `buscarPorCpf`, `listar` | Agregação: guarda uma lista de `Cliente`. Cria `Cliente`. Usada por `RegistroLocacoes` |
| `ConsultaVeiculos` | Listagem e consulta de veículos por placa e disponibilidade (RF03)<br>**Responsável:** Gustavo Bruno (@ovatsugo) | `listar`, `listarDisponiveis`, `buscarPorPlaca`, `verificarDisponibilidade` | Associação: recebe a lista de `Veiculo` de `CadastroVeiculos`. Usada por `RegistroLocacoes` |
| `RegistroLocacoes` | Registro de locações com cliente, veículo disponível e dias válidos (RF04)<br>**Responsável:** Laura da Rocha (@codedbylaura): `registrarLocacao` e `listar`. Matheus Audiere (@mateusaudiere): método `restaurar` (carga do banco) | Lista de locações; `registrarLocacao(idCliente, placa, dias)`, `restaurar`, `listar` | Associação: usa `CadastroClientes` e `ConsultaVeiculos`. Agregação: guarda uma lista de `Locacao`. Cria `Locacao` e chama `Veiculo.marcarComoLocado()`. Sua lista é compartilhada com `DevolucaoVeiculos` |
| `DevolucaoVeiculos` | Devolução e liberação do veículo (RF06)<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `devolver(placa)` | Associação: recebe a lista de `Locacao` de `RegistroLocacoes`. Chama `Locacao.encerrar()` e `Veiculo.marcarComoDisponivel()` |
| `ConsultaLocacoes` | Consulta de locações com valor e situação (RF07)<br>**Responsável:** Ana Clara Pacheco (@anaclarapachecoo) | `listarTodas`, `listarAtivas`, `listarEncerradas`, `gerarRelatorioLocacoes`, `gerarRelatorioAtivas`, `gerarRelatorioEncerradas` | Associação: usa `RegistroLocacoes`. Dependência: lê dados de `Locacao`, `Cliente` e `Veiculo` |
| `SistemaLocadora` | Fachada da interface gráfica: aplica as regras em memória e grava no banco em transação<br>**Responsável:** Matheus Audiere (@mateusaudiere): bônus de banco e interface | `cadastrarVeiculo`, `cadastrarCliente`, `registrarLocacao`, `devolver`, `simular`, `carregarDadosExemplo`, consultas, `gravar` | Composição: cria e mantém todos os serviços acima. Associação: `ConexaoBanco`, `ClienteDAO`, `VeiculoDAO`, `LocacaoDAO`. Dependência: usa `Locavel` em `simular` |
| `Main` | Menu de console com os requisitos obrigatórios (dados em memória)<br>**Responsável:** Laura da Rocha (@codedbylaura): menu, `Scanner`, objetos compartilhados e opções de locação (RF04) e simulação (RF05). Nicoli Félix (@nicole-felix): opção de cadastro de veículos. Gustavo Bruno (@ovatsugo): opções de cadastro de cliente e consulta de veículos. Matheus Audiere (@mateusaudiere): opção de devolução. Ana Clara Pacheco (@anaclarapachecoo): integração da opção 6 (consulta de locações) | Opções 1 a 8 e 0; `opcaoRegistrarLocacao`, `opcaoSimularValor`, `lerTexto`, `lerInteiro`, `lerDecimal` | Dependência: usa `CadastroClientes`, `CadastroVeiculos`, `ConsultaVeiculos`, `RegistroLocacoes`, `DevolucaoVeiculos`, `ConsultaLocacoes` e `MenuConsultaLocacoes`. Usa `Veiculo` como `Locavel` |
| `MenuConsultaLocacoes` | Submenu de consulta de locações<br>**Responsável:** Ana Clara Pacheco (@anaclarapachecoo) | `exibir()`: todas, ativas ou encerradas | Associação: usa `ConsultaLocacoes` e o `Scanner` do `Main` |
| `MainWeb` | Ponto de entrada do bônus (banco + interface web)<br>**Responsável:** Matheus Audiere (@mateusaudiere): bônus de banco e interface | `main`, `abrirNavegador` | Dependência: cria `ConexaoBanco`, `SistemaLocadora` e `ServidorWeb` |
| `ConexaoBanco` | Abre a conexão JDBC com o H2 e cria as tabelas a partir de `database/schema.sql`<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `getConexao()`, `close()` | Interface: implementa `AutoCloseable`. Usada por `MainWeb` e `SistemaLocadora` |
| `ClienteDAO` | Acesso à tabela `cliente`<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `inserir`, `listar` | Associação: usa `Connection`. Dependência: `Cliente` |
| `VeiculoDAO` | Acesso à tabela `veiculo`; a coluna `tipo` decide se é criado um `Carro` ou uma `Moto`<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `inserir`, `atualizarDisponibilidade`, `listar` | Associação: usa `Connection`. Dependência: `Veiculo`, `Carro`, `Moto` |
| `LocacaoDAO` | Acesso à tabela `locacao`<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `inserir`, `encerrar`, `listar` | Associação: usa `Connection`. Dependência: `Locacao`, `Cliente`, `Veiculo` |
| `Json` | Conversor JSON mínimo, sem bibliotecas externas<br>**Responsável:** Matheus Audiere (@mateusaudiere) | `escrever`, `ler`, `lerObjeto` | Usado por `ServidorWeb`; lança `RegraNegocioException` |
| `ServidorWeb` | Servidor HTTP da interface gráfica (`HttpServer` do JDK)<br>**Responsável:** Matheus Audiere (@mateusaudiere) | construtor com `SistemaLocadora` e porta; `iniciar()`, `parar()` | Associação: usa `SistemaLocadora` e `Json`. Dependência: `Cliente`, `Veiculo`, `Locacao` |

## Decisões de projeto

- **Herança:** `Carro` e `Moto` herdam de `Veiculo`, que concentra placa, modelo, diária e disponibilidade. Cada subclasse define apenas o que muda: o tipo e a regra de cálculo do valor.
- **Classe/método abstrato:** `Veiculo` é abstrata, pois não existe "veículo genérico" para locar, e declara `getTipo()` como método abstrato. Ela também não implementa `calcularValorLocacao`, deixando a regra para as subclasses concretas.
- **Polimorfismo:** a chamada `veiculo.calcularValorLocacao(dias)` executa a regra de `Carro` ou de `Moto` conforme o objeto, sem `if` por tipo. Ela ocorre no construtor de `Locacao` (valor da locação registrada), em `Main.opcaoSimularValor` e em `SistemaLocadora.simular` (simulação). Ao ler do banco, `VeiculoDAO` instancia a subclasse correta e o polimorfismo continua valendo.
- **Interface Java:** `Locavel` define o contrato `calcularValorLocacao(int dias)`. `Veiculo` a implementa com `implements`, e as simulações usam uma variável do tipo `Locavel`.
- **Exceção personalizada:** `RegraNegocioException` representa violações das regras do sistema (placa ou CPF duplicados, dias menores ou iguais a zero, veículo indisponível, locação não encontrada, dados vazios). O `Main` captura a exceção, mostra a mensagem e mantém o menu disponível.
- **Ordem do registro da locação:** em `RegistroLocacoes.registrarLocacao`, a disponibilidade é verificada e o objeto `Locacao` (com suas validações e o cálculo do valor) é criado antes de `marcarComoLocado()`. Assim, se uma validação falhar, por exemplo com dias inválidos, o veículo continua disponível.
- **Separação em camadas:** as regras de negócio ficam em `entities` e `services`, que trabalham em memória. A persistência existe apenas no `MainWeb`, por meio da fachada `SistemaLocadora`, que valida em memória e depois grava no banco em transação.
  
## Diagrama

```mermaid
classDiagram
    class Locavel {
        <<interface>>
        +calcularValorLocacao(int dias) double
    }
    class Veiculo {
        <<abstract>>
        -String placa
        -String modelo
        -double valorDiaria
        -boolean disponivel
        +getTipo() String
        +marcarComoLocado()
        +marcarComoDisponivel()
    }
    class Carro {
        -taxaFixa = 40.0
        +calcularValorLocacao(int dias) double
    }
    class Moto {
        -diasParaDesconto = 7
        -desconto = 0.10
        +calcularValorLocacao(int dias) double
    }
    class Cliente {
        -int id
        -String nome
        -String cpf
    }
    class Locacao {
        -int dias
        -double valorTotal
        -boolean ativa
        +encerrar()
    }
    class RegistroLocacoes {
        +registrarLocacao(idCliente, placa, dias) Locacao
        +listar() List
    }
    class DevolucaoVeiculos {
        +devolver(placa) Locacao
    }
    class ConsultaLocacoes
    class RegraNegocioException

    Locavel <|.. Veiculo
    Veiculo <|-- Carro
    Veiculo <|-- Moto
    Locacao --> Cliente
    Locacao --> Veiculo
    RegistroLocacoes --> Locacao : cria
    DevolucaoVeiculos --> Locacao : encerra
    ConsultaLocacoes --> RegistroLocacoes : consulta
```

[Inserir imagem ou código de diagrama; opcional quando houver descrição equivalente suficiente.]
