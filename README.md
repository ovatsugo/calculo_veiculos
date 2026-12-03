# Sistema de Locação de Veículos

**Universidade de Pernambuco — Campus Garanhuns**  
**Curso:** Licenciatura em Computação  
**Disciplina:** Programação II — 2026.2  
**Professor:** Victor Ferreira  
**Grupo:** Ana Clara Pacheco, Gustavo Bruno, Laura da Rocha, Matheus Audiere, Nicoli Félix


## 1. Identificação e prazos

| Marco | Prazo | Entrega esperada |
|---|---|---|
| Divulgação do GitHub | **23/11/2026** | Repositório público, integrantes identificados, README inicial, estrutura e commit de desenvolvimento |
| Entrega definitiva | **02/12/2026, até 23h59** | Código, documentação e tag `entrega-2026-12-02` |
| Apresentação | **07/12/2026** | Demonstração, explicação técnica e arguição individual |

**Link do repositório:** https://github.com/ovatsugo/calculo_veiculos  
**Commit da entrega (hash):** `[preencher após a entrega]`  
**Tag da entrega:** `entrega-2026-12-02`

## 2. Objetivo

Desenvolver uma aplicação Java para cadastrar clientes e veículos, registrar locações e devoluções, consultar informações e calcular valores conforme regras específicas para carros e motocicletas. O sistema deve demonstrar classes, encapsulamento, herança, abstração, polimorfismo, interfaces e tratamento de exceções.

## 3. Equipe, responsabilidades e contribuições

O preenchimento desta seção é **obrigatório**. Cada integrante deve aparecer com seu usuário real do GitHub. Até **23/11**, preencher a coluna *Responsabilidades planejadas*. Até **02/12**, atualizar *Entregas realizadas* e indicar evidências verificáveis no histórico. É possível revisar a distribuição de tarefas ao longo do trabalho, registrando as mudanças.

| Integrante | GitHub | Responsabilidades planejadas | Entregas efetivamente realizadas | Evidências (commits/PRs) |
|---|---|---|---|---|
| Nicoli Félix Assunção | @nicole-felix | **RF01** — Cadastro de carros e motocicletas sem placa duplicada.| • **Modelo base:** `RegraNegocioException`, interface `Locavel` e classe abstrata `Veiculo` com validações.<br>• **Especializações:** Classes `Carro` e `Moto`.<br>• **Regras e Menu:** `CadastroVeiculos` com bloqueio de placa duplicada e opção no menu `Main`.<br>• **Arquitetura:** Reorganização dos pacotes em `entities`, `services` e `exceptions`.|**Commits:**<br>• Exceção de negócio: [`10dc496`](https://github.com/ovatsugo/calculo_veiculos/commit/10dc496);<br>• Interface `Locavel`:[`89f8750`](https://github.com/ovatsugo/calculo_veiculos/commit/89f8750);<br>• Classe `Veiculo`: [`4872e52`](https://github.com/ovatsugo/calculo_veiculos/commit/4872e52);<br>• Classe `Carro`:[`776b946`](https://github.com/ovatsugo/calculo_veiculos/commit/776b946);<br>• Classe `Moto`:[`166ccd1`](https://github.com/ovatsugo/calculo_veiculos/commit/166ccd1);<br>• `CadastroVeiculos`: [`a39aff4`](https://github.com/ovatsugo/calculo_veiculos/commit/a39aff4);<br>• Reorganização dos pacotes:[`92df9a4`](https://github.com/ovatsugo/calculo_veiculos/commit/92df9a4);<br>• Opção de cadastro no menu: [`9ae710b`](https://github.com/ovatsugo/calculo_veiculos/commit/9ae710b)<br><br>**PRs:**<br>• Cadastro: [#1](https://github.com/ovatsugo/calculo_veiculos/pull/1);<br>• Pacotes: [#3](https://github.com/ovatsugo/calculo_veiculos/pull/3);<br>• Menu: [#4](https://github.com/ovatsugo/calculo_veiculos/pull/4).|
| Gustavo Bruno Granja | @ovatsugo | **RF02** — Cadastro de clientes com identificador único e CPF sem duplicidade.<br>**RF03** — Listagem e consulta de veículos por placa e disponibilidade. | • **Cliente:** classe `Cliente` com id, nome e CPF encapsulados; validação de nome e id; normalização do CPF (remove pontos e traço e exige 11 dígitos).<br>• **RF02:** `CadastroClientes` com id sequencial automático, bloqueio de CPF duplicado e buscas por id e por CPF, com `RegraNegocioException` para cliente inexistente.<br>• **RF03:** `ConsultaVeiculos` com listagem geral, listagem de disponíveis, busca por placa (ignora maiúsculas e espaços) e verificação de disponibilidade.<br>• **Menu:** `opcaoCadastrarCliente` e `opcaoConsultarVeiculos` (submenu com 4 consultas) no `Main`. | **Commits:**<br>• Classes `Cliente`, `CadastroClientes` e `ConsultaVeiculos` (RF02 e RF03): [`4696cdd`](https://github.com/ovatsugo/calculo_veiculos/commit/4696cdd);<br>• Opções de cadastro de cliente e consulta de veículos no `Main`: [`c1d62d3`](https://github.com/ovatsugo/calculo_veiculos/commit/c1d62d3) |
| [Laura da Rocha Correia] | [@codedbylaura] | [**RF04** — Registro de locação com cliente, veículo disponível e dias válidos.] e [**RF05** — Cálculo polimórfico: carro (diária × dias + R$ 40,00); motocicleta (diária × dias, com 10% de desconto a partir de sete dias).] | • **RF04:** classe `Locacao` com validações (cliente e veículo não nulos e dias maiores que zero) e `toString`; classe `RegistroLocacoes` com `registrarLocacao` (verifica a disponibilidade do veículo antes de registrar) e `listar`.<br>• **Integração com o veículo:** métodos `marcarComoLocado` (lança `RegraNegocioException` se o veículo já estiver locado) e `marcarComoDisponivel` na classe `Veiculo`. • **RF05:** cálculo polimórfico do valor da locação. O método `calcularValorLocacao(int dias)`, declarado na interface `Locavel`, é sobrescrito em cada subclasse de `Veiculo`: `Carro` (diária × dias + taxa fixa de R$ 40,00) e `Moto` (diária × dias, com 10% de desconto a partir de sete dias). Ambas lançam `RegraNegocioException` para dias menores ou iguais a zero. A classe `Locacao` chama `veiculo.calcularValorLocacao(dias)` no construtor e guarda o resultado em `valorTotal`, sem precisar saber se o veículo é carro ou moto. | **Commits:**<br>• `marcarComoLocado` e `marcarComoDisponivel`: [`38861eb`](https://github.com/ovatsugo/calculo_veiculos/commit/38861eb);<br>• Classe `Locacao`: [`48ecb77`](https://github.com/ovatsugo/calculo_veiculos/commit/48ecb774eb3298536b2f6927abc2069961b30739);<br>• Cálculo no construtor, validação de dias e `toString`: [`31aaf7d`](https://github.com/ovatsugo/calculo_veiculos/commit/31aaf7d);<br>• `RegistroLocacoes`: [`ba8b2e4`](https://github.com/ovatsugo/calculo_veiculos/commit/ba8b2e4);<br>• Cálculo do `Carro`: [`6c612f7`](https://github.com/ovatsugo/calculo_veiculos/commit/6c612f7);<br>• Cálculo da `Moto`: [`c1c3b04`](https://github.com/ovatsugo/calculo_veiculos/commit/c1c3b04);<br>• Verificação de disponibilidade antes de registrar: [`ed50d01`](https://github.com/ovatsugo/calculo_veiculos/commit/ed50d01);<br>• Menu de console no `Main`: [`73817f9`](https://github.com/ovatsugo/calculo_veiculos/commit/73817f9) |
| Matheus Audiere da Silva Oliveira | @mateusaudiere | **RF06** — Devolução e liberação do veículo. Bônus: banco de dados e interface gráfica. | • **RF06:** classe `DevolucaoVeiculos` (encerra a locação ativa da placa e libera o veículo) e opção 5 do menu.<br>• **Bônus banco:** H2 via JDBC (`persistence`, `database/schema.sql`), persistência entre execuções com transação.<br>• **Bônus interface:** interface web (`web/`, `src/web`, `MainWeb`) integrada a cadastro, consulta, locação e devolução. | **Commits:**<br>• Devolução: [`e8379c3`](https://github.com/ovatsugo/calculo_veiculos/commit/e8379c3);<br>• Validação da placa: [`ef27166`](https://github.com/ovatsugo/calculo_veiculos/commit/ef27166);<br>• Opção no menu: [`25c9859`](https://github.com/ovatsugo/calculo_veiculos/commit/25c9859)<br><br>**PRs:**<br>• Banco e interface: [#6](https://github.com/ovatsugo/calculo_veiculos/pull/6) |
| Ana Clara Pereira Pacheco | @anaclarapachecoo | **RF07** — Consulta de locações com valor e situação. | • **Consulta:** classe `ConsultaLocacoes` (`services`) com `listarTodas`, `listarAtivas` e `listarEncerradas`, que filtram a lista do `RegistroLocacoes` sem alterá-la, e três relatórios em texto com cliente (nome e ID), veículo (tipo, modelo e placa), dias contratados, valor total em reais e situação (Ativa/Encerrada).<br>• **Menu de console:** `MenuConsultaLocacoes`, submenu da opção 6 do `Main`, que trata entrada inválida (letra ou número fora do menu) sem encerrar o programa.<br>• **Reaproveitamento:** a mesma `ConsultaLocacoes` é usada pela interface web, na rota `GET /api/locacoes` (com `?situacao=ativas` ou `encerradas`).<br>• **Verificação:** testado pelo menu com locação ativa e com locação encerrada pela devolução (opção 5). | **Commits:**<br>• Classe `ConsultaLocacoes` e listagem: [`08c31e2`](https://github.com/ovatsugo/calculo_veiculos/commit/08c31e2);<br>• Filtro por situação e relatório formatado: [`de43655`](https://github.com/ovatsugo/calculo_veiculos/commit/de43655);<br>• Submenu e integração à opção 6 do `Main`: [`279947c`](https://github.com/ovatsugo/calculo_veiculos/commit/279947c) |

> Ajuste a quantidade de linhas ao número real de integrantes. **Planejamento não equivale a comprovação de autoria.** A avaliação individual considerará as alterações efetivas e a capacidade de explicá-las. A distribuição acima é apenas ilustrativa; não há obrigação de manter essas atribuições.

### 3.1 Registro de decisões e redistribuição de tarefas

| Data | Decisão ou redistribuição | Responsáveis | Evidência |
|---|---|---|---|
| 29/11 | Base do modelo (`RegraNegocioException`, `Locavel` e `Veiculo`) enviada direto na `main` para liberar os demais requisitos | @nicole-felix | [`10dc496`](https://github.com/ovatsugo/calculo_veiculos/commit/10dc496), [`89f8750`](https://github.com/ovatsugo/calculo_veiculos/commit/89f8750), [`4872e52`](https://github.com/ovatsugo/calculo_veiculos/commit/4872e52) | 
| 30/11 | Carro e Moto entregues no RF01 com o cálculo de valor como esqueleto; o cálculo real ficou com a responsável pelo RF05 | @nicole-felix, @codedbylaura | [`776b946`](https://github.com/ovatsugo/calculo_veiculos/commit/776b946), [`166ccd1`](https://github.com/ovatsugo/calculo_veiculos/commit/166ccd1), [`6c612f7`](https://github.com/ovatsugo/calculo_veiculos/commit/6c612f7), [`c1c3b04`](https://github.com/ovatsugo/calculo_veiculos/commit/c1c3b04) |
| 30/11 | RF02 e RF03 implementados em classes próprias (`Cliente`, `CadastroClientes` e `ConsultaVeiculos`), e não dentro do `Main`, para separar regra de negócio e interface e evitar conflito de edição com o cadastro de veículos (RF01) | @ovatsugo | [`4696cdd`](https://github.com/ovatsugo/calculo_veiculos/commit/4696cdd) |
| 30/11 | `ConsultaVeiculos` consulta a lista de veículos mantida pelo `CadastroVeiculos` (RF01), sem criar um cadastro paralelo, para que a disponibilidade exibida seja sempre a mesma usada na locação | @ovatsugo | [`4696cdd`](https://github.com/ovatsugo/calculo_veiculos/commit/4696cdd) |
| 30/11 | CPF armazenado somente com os 11 dígitos: a entrada pode vir com pontos e traço, mas é normalizada antes da comparação, para impedir que o mesmo CPF seja cadastrado duas vezes em formatos diferentes | @ovatsugo | [`4696cdd`](https://github.com/ovatsugo/calculo_veiculos/commit/4696cdd) |
| 01/12 | Reorganização dos pacotes em `entities`, `services` e `exceptions`, alterando apenas as linhas `package` e `import` | @nicole-felix | [PR #3](https://github.com/ovatsugo/calculo_veiculos/pull/3), [`92df9a4`](https://github.com/ovatsugo/calculo_veiculos/commit/92df9a4) |
| 01/12 | Opção de cadastro de carros e motos integrada ao menu; erros de regra de negócio exibem o motivo e o menu continua disponível | @nicole-felix | [PR #4](https://github.com/ovatsugo/calculo_veiculos/pull/4), [`9ae710b`](https://github.com/ovatsugo/calculo_veiculos/commit/9ae710b) |
| 02/12 | Bônus de banco de dados e interface gráfica desenvolvidos por @mateusaudiere e integrados como trabalho do grupo, com os demais integrantes como coautores | @mateusaudiere, @ovatsugo, @codedbylaura, @nicole-felix, @anaclarapachecoo | [PR #6](https://github.com/ovatsugo/calculo_veiculos/pull/6) |
| 01/12 | Menu de console criado no `Main` com opções para RF01 a RF07; implementadas as opções de locação (RF04) e simulação de valor (RF05), com esqueletos dos demais requisitos para o grupo completar | @codedbylaura | [`73817f9`](https://github.com/ovatsugo/calculo_veiculos/commit/73817f9) |
| 02/12 | Submenu de consulta de locações e integração à opção 6 do menu (RF07) enviados direto na `main`, porque a branch local foi criada a partir de `origin/main` e o push seguiu para ela | @anaclarapachecoo | [`279947c`](https://github.com/ovatsugo/calculo_veiculos/commit/279947c) |
| 02/12 | Integração ao menu: `opcaoCadastrarCliente` e `opcaoConsultarVeiculos` implementadas nos métodos que já existiam no `Main`, sem alterar os métodos dos demais requisitos; a consulta de veículos virou um submenu com quatro opções | @ovatsugo | [`c1d62d3`](https://github.com/ovatsugo/calculo_veiculos/commit/c1d62d3) |
## 4. Funcionalidades obrigatórias

Atualizar o status somente após implementar e verificar cada requisito.

- [X] **RF01** — Cadastro de carros e motocicletas sem placa duplicada.
- [X] **RF02** — Cadastro de clientes com identificador único e CPF sem duplicidade.
- [X] **RF03** — Listagem e consulta de veículos por placa e disponibilidade.
- [X] **RF04** — Registro de locação com cliente, veículo disponível e dias válidos.
- [X] **RF05** — Cálculo polimórfico: carro (diária × dias + R$ 40,00); motocicleta (diária × dias, com 10% de desconto a partir de sete dias).
- [X] **RF06** — Devolução e liberação do veículo.
- [X] **RF07** — Consulta de locações com valor e situação.

### 4.1 Conceitos de POO a demonstrar

- [X] Classes, objetos, métodos e construtores.
- [X] Encapsulamento, validação de estado e uso pertinente de `this`.
- [X] Herança entre tipos de veículos.
- [X] Classe abstrata e método abstrato.
- [X] Sobrescrita e polimorfismo em operação efetiva.
- [X] Interface Java declarada com `interface` e implementada com `implements`.
- [X] Tratamento de exceções com `try`, `catch`, `throw` e exceção personalizada.

## 5. Funcionalidades bônus (opcionais)

- [X] **Banco de dados (+0,5)**: integração funcional com banco relacional, armazenamento e recuperação dos registros, persistência entre execuções e instruções de configuração.
- [X] **Interface gráfica (+0,5)**: telas funcionais integradas a cadastro, consulta, locação e devolução.

Detalhes dos dois bônus (arquitetura, modelo do banco, telas e rotas da API) em [`docs/BANCO_E_INTERFACE.md`](docs/BANCO_E_INTERFACE.md).

**Observação:** a interface Java exigida no código é diferente da interface gráfica bônus. Os bônus são independentes e a nota total é limitada a 10,0.

## 6. Tecnologias e organização

| Item | Escolha do grupo |
|---|---|
| Versão do JDK | 17 ou superior (testado com JDK 21) |
| IDE | [Eclipse] |
| Organização de pacotes | `application`, `entities`, `services`, `exceptions`, `persistence` (JDBC), `web` (servidor da interface) |
| Biblioteca ou gerenciador de dependências (se houver) | Sem gerenciador; único JAR externo: `lib/h2-2.3.232.jar` |
| Banco de dados (se houver) | H2 Database 2.3 embutido via JDBC (`database/schema.sql`, dados em `database/locadora.mv.db`) |
| Interface gráfica (se houver) | Web (HTML/CSS/JS na pasta `web/`) servida pelo `HttpServer` do JDK em `http://localhost:8080` |

Estrutura do projeto:
```text
.
├── README.md                        # apresentação, equipe e evidências
├── CONTRIBUTING.md                  # padrão de commits e colaboração
├── .gitignore                       # arquivos que não devem ser enviados
├── .github/
│   └── pull_request_template.md     # roteiro de revisão
├── lib/
│   └── h2-2.3.232.jar               # driver do banco H2
├── src/
│   ├── application/                 # Main (console) e MainWeb (interface + banco)
│   ├── entities/                    # Veiculo, Carro, Moto, Locavel, Cliente, Locacao
│   ├── services/                    # cadastros, consultas, locação e devolução
│   ├── exceptions/                  # RegraNegocioException
│   ├── persistence/                 # DAOs e conexão JDBC
│   └── web/                         # servidor HTTP da interface
├── web/                             # HTML, CSS e JS da interface
├── docs/
│   ├── MODELAGEM.md                 # classes e relações
│   ├── CASOS_DE_TESTE.md            # verificações manuais
│   └── BANCO_E_INTERFACE.md         # detalhes dos bônus
└── database/
    └── schema.sql                   # script do banco
```

## 7. Como compilar e executar

**Pré-requisitos:** JDK 17 ou superior. O driver do banco já está em `lib/h2-2.3.232.jar` (nada para instalar).

Há dois pontos de entrada:

| Classe | O que abre | Persistência |
|---|---|---|
| `application.Main` | Menu de console (requisitos obrigatórios) | Em memória |
| `application.MainWeb` | Interface gráfica + banco de dados (bônus) | Banco H2 (`database/locadora.mv.db`) |

**No Eclipse**

1. *File → Import → Existing Projects into Workspace* (ou crie um projeto Java apontando para esta pasta) e marque `src` como pasta de código-fonte.
2. Clique com o botão direito em `lib/h2-2.3.232.jar` → *Build Path → Add to Build Path*.
3. Execute `src/application/MainWeb.java` (*Run As → Java Application*). O navegador abre em `http://localhost:8080`. O diretório de trabalho deve ser a raiz do projeto (padrão do Eclipse).
4. Para encerrar, pressione ENTER no console do Eclipse.

**No terminal** (a partir da raiz do projeto)

```bash
# Linux / macOS
javac -encoding UTF-8 -d bin -cp lib/h2-2.3.232.jar $(find src -name "*.java")
java -cp "bin:lib/h2-2.3.232.jar" application.MainWeb

# Windows (PowerShell)
javac -encoding UTF-8 -d bin -cp lib/h2-2.3.232.jar (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "bin;lib/h2-2.3.232.jar" application.MainWeb
```

Para usar outra porta: `java -cp ... application.MainWeb 9090`. O menu de console continua com `java -cp bin application.Main`.

**Exemplo de uso:** no Painel, clique em *Carregar dados de exemplo* (clientes e veículos fictícios). Depois use *Nova locação*: escolha o cliente, o veículo e os dias. O valor é calculado pelo Java. Registre a devolução em *Devolução*. Feche e abra o `MainWeb` de novo: os dados continuam lá. Para zerar o banco, apague `database/locadora.mv.db` com o programa fechado.

> Antes da entrega, substitua esta seção por instruções que outra pessoa consiga reproduzir. Não inclua senhas nem dados reais de clientes.

## 8. Casos de teste e limitações

Os cenários e resultados estão em [`docs/CASOS_DE_TESTE.md`](docs/CASOS_DE_TESTE.md).  
**Limitações conhecidas:**
- A placa só é validada quanto a vazio e duplicidade; o formato (por exemplo, padrão Mercosul) não é verificado.
- O menu de console (`application.Main`) guarda os dados apenas em memória; a persistência existe somente no `MainWeb`.
- Os valores monetários usam `double`, sem arredondamento especial além da formatação exibida.

## 9. Histórico de colaboração

Padrão obrigatório sugerido para as mensagens: **Conventional Commits**, detalhado em [`CONTRIBUTING.md`](CONTRIBUTING.md).

```text
feat(veiculos): implementa cadastro com validacao de placa
fix(locacao): impede locacao de veiculo indisponivel
docs(readme): registra responsabilidades e instrucoes de execucao
refactor(calculo): separa regras de carros e motos
test(locacao): adiciona verificacao de dias invalidos
```

**Atenção:** a quantidade de commits não equivale, por si só, à contribuição. Serão examinadas a relevância das mudanças e a atribuição correta dos autores. Evitar reescrever o histórico de contribuições, especialmente após a entrega.

## 10. Versão final da avaliação

Ao concluir o trabalho, criar a tag sobre o commit da versão avaliada:

```bash
git tag entrega-2026-12-02
git push origin entrega-2026-12-02
git rev-parse HEAD
```

Registrar no início deste README o hash produzido pelo último comando. A tag deverá apontar para o código efetivamente entregue até **02/12/2026, 23h59**.

---

**Referências de convenções:** [Conventional Commits 1.0.0](https://www.conventionalcommits.org/pt-br/v1.0.0/) · [Documentação do GitHub](https://docs.github.com/)
