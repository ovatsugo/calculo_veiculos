# Casos de verificação funcional

Este documento registra os cenários verificados, os dados fictícios usados, o procedimento, o resultado esperado, o resultado observado e a situação de cada caso.

## Como os testes foram feitos

| Item | Valor |
|---|---|
| Data | 02/12/2026 |
| Versão testada | `main` no commit `7385e2d` (código Java idêntico ao do PR #6) |
| Ambiente | JDK 21, compilação com `javac -encoding UTF-8` |
| Menu de console | `application.Main`, com as entradas digitadas na ordem indicada em cada caso; cada caso começa com o sistema vazio |
| Interface e banco | `application.MainWeb` com banco H2 vazio (`database/locadora.mv.db` apagado antes) |

**Dados de exemplo (opção 8 do menu):** clientes `1` (Maria Silva) e `2` (João Souza); carro `ABC1D23` (diária R$ 100,00) e moto `XYZ9K88` (diária R$ 50,00). Todos os dados são fictícios.

## 1. Casos obrigatórios (CT01 a CT09)

| ID | Cenário | Procedimento (entradas no menu) | Resultado esperado | Resultado observado | Situação |
|---|---|---|---|---|---|
| CT01 | Cadastrar veículo com placa inédita | `1` → tipo `1` (Carro) → placa `AAA1A11` → modelo `Gol` → diária `100` | Cadastro aceito | "Veículo cadastrado com sucesso!" — `[Carro] Placa: AAA1A11 \| Modelo: Gol \| Diária: R$ 100.00 \| Disponível` | Aprovado |
| CT02 | Cadastrar dois veículos com mesma placa | CT01 e depois `1` → tipo `2` (Moto) → placa `aaa1a11` (minúscula) → modelo `X` → diária `50` | Segunda tentativa recusada | "Não foi possível cadastrar o veículo: Já existe veículo cadastrado com a placa AAA1A11." A placa em minúsculas também foi reconhecida como repetida. | Aprovado |
| CT03 | Locar carro por 2 dias com diária de R$ 100 | Carro `AAA1A11` de R$ 100; cliente `Ana` / `11122233344`; `4` → cliente `1` → placa `AAA1A11` → dias `2` | Total de R$ 240 | "Locação registrada com sucesso!" — Situação: Ativa — **Total: R$ 240.00** (100 × 2 + 40) | Aprovado |
| CT04 | Locar motocicleta por 7 dias com diária de R$ 100 | Moto `MOT1A11` de R$ 100; cliente `Ana`; `4` → cliente `1` → placa `MOT1A11` → dias `7` | Total de R$ 630 | "Locação registrada com sucesso!" — Situação: Ativa — **Total: R$ 630.00** (100 × 7 − 10%) | Aprovado |
| CT05 | Locar veículo já indisponível | Dados de exemplo; `4` → cliente `1` → `ABC1D23` → `2`; depois `4` → cliente `2` → `ABC1D23` → `3` | Operação recusada e estado preservado | "Não foi possível registrar a locação: Veículo: ABC1D23 indisponível para locação." A primeira locação continuou ativa e o veículo continuou locado (opção `3` → `4` → `ABC1D23`: "O veículo ABC1D23 está locado."). | Aprovado |
| CT06 | Informar 0 dias para locação | Dados de exemplo; `4` → cliente `1` → `ABC1D23` → dias `0` | Operação recusada com mensagem clara | "Não foi possível registrar a locação: A quantidade de dias deve ser maior que zero." O veículo continuou disponível. | Aprovado |
| CT07 | Devolver veículo de locação ativa | Dados de exemplo; locar `ABC1D23` por 2 dias; `5` → `abc1d23`; depois `3` → `4` → `ABC1D23` | Locação encerrada e veículo disponível | Devolução registrada e locação encerrada. Consulta: "O veículo ABC1D23 está disponível." | Aprovado |
| CT08 | Devolver veículo sem locação ativa | Dados de exemplo; `5` → `ABC1D23` (sem locar antes) | Operação recusada | "Não foi encontrado uma locação ativa para esta placa ABC1D23." | Aprovado |
| CT09 | Reiniciar aplicativo após cadastrar dados (somente bônus JDBC) | `MainWeb`: carregar exemplo, cadastrar cliente e veículo, registrar locações e uma devolução; encerrar e executar de novo | Dados persistidos recuperados | Resumo, clientes e locações idênticos antes e depois de reiniciar. Os veículos locados continuaram indisponíveis: nova tentativa de locar `PEG4F56` foi recusada. | Aprovado |

**Observação:** os valores de CT03 e CT04 são dados fictícios que aplicam as fórmulas do enunciado. Carro: diária × dias + R$ 40,00. Moto: diária × dias, com 10% de desconto a partir de 7 dias.

## 2. Casos complementares — validações e regras

| ID | Cenário | Procedimento | Resultado esperado | Resultado observado | Situação |
|---|---|---|---|---|---|
| CT10 | Moto por 6 dias (um dia antes do desconto) | Moto R$ 100; `7` → placa → `6` | R$ 600,00, sem desconto | "Moto MOT1A11 por 6 dia(s): R$ 600.00" | Aprovado |
| CT11 | Carro por 1 dia | Carro R$ 100; `7` → placa → `1` | R$ 140,00 | "Carro AAA1A11 por 1 dia(s): R$ 140.00" | Aprovado |
| CT12 | Locar de novo após a devolução | Locar `ABC1D23`, devolver, locar para o cliente `2` por 3 dias | Locação aceita | "Locação registrada com sucesso!" — Total: R$ 340.00 | Aprovado |
| CT13 | Devolver duas vezes a mesma placa | Locar, devolver e devolver de novo | Segunda devolução recusada | "Não foi encontrado uma locação ativa para esta placa ABC1D23." | Aprovado |
| CT14 | Devolver com placa vazia | `5` → (Enter) | Recusado | "Não foi possível devolver o veículo: A placa não pode estar com valores invalidos." | Aprovado |
| CT15 | Locação com dias negativos | `4` → `1` → `ABC1D23` → `-3` | Recusado | "A quantidade de dias deve ser maior que zero." | Aprovado |
| CT16 | Locação para cliente inexistente | `4` → `99` → `ABC1D23` → `2` | Recusado | "Cliente não encontrado para o identificador 99." | Aprovado |
| CT17 | Locação de placa inexistente | `4` → `1` → `ZZZ0Z00` → `2` | Recusado | "Veículo não encontrado para a placa ZZZ0Z00." | Aprovado |
| CT18 | Locação sem clientes cadastrados | Só um veículo; `4` | Recusado | "Não há clientes cadastrados. Cadastre um cliente antes de locar." | Aprovado |
| CT19 | CPF repetido em outro formato | `123.456.789-09` e depois `12345678909` | Segundo cadastro recusado | "Já existe um cliente cadastrado com este CPF." | Aprovado |
| CT20 | CPF com letras ou curto | `123abc` e `123` | Recusado | "CPF inválido: informe 11 dígitos numéricos." | Aprovado |
| CT21 | Nome do cliente vazio | Nome só com espaços | Recusado | "O nome do cliente não pode ser vazio." | Aprovado |
| CT22 | Diária zero ou negativa | Diária `0` e `-5` | Recusado | "A diária deve ser maior que zero." | Aprovado |
| CT23 | Diária com texto | Diária `abc` | Recusado sem encerrar o programa | "Entrada inválida: "abc" não é um número." | Aprovado |
| CT24 | Diária com vírgula | Diária `99,90` | Aceito | "Veículo cadastrado com sucesso!" | Aprovado |
| CT25 | Placa ou modelo vazio | Placa vazia; modelo vazio | Recusado | "A placa não pode ser vazia." / "O modelo não pode ser vazio." | Aprovado |
| CT26 | Tipo de veículo inválido | `1` → tipo `3` | Recusado | "Tipo inválido. Escolha 1 (Carro) ou 2 (Moto)." | Aprovado |
| CT27 | Opção de menu inexistente ou letra | `9` e `abc` | Recusado sem encerrar o programa | "Opção inválida. Escolha um número do menu." / "Entrada inválida: "abc" não é um número inteiro." | Aprovado |
| CT28 | Consulta de veículo por placa (RF03) | Dados de exemplo; `3` → `3` → `xyz9k88` | Veículo encontrado | Dados da moto `XYZ9K88` exibidos | Aprovado |
| CT29 | Listar veículos disponíveis (RF03) | Locar `ABC1D23`; `3` → `2` | Só `XYZ9K88` | Apenas a moto `XYZ9K88` listada | Aprovado |
| CT30 | Locações ativas e encerradas (RF07) | Locar os 2 veículos, devolver `XYZ9K88`; `6` → `2` e `6` → `3` | Separação correta, com valor e situação | Lista de ativas e lista de encerradas corretas, com "Valor total" e "Situação: Encerrada" | Aprovado |
| CT31 | Consulta sem locações (RF07) | `6` → `1` com o sistema vazio | Mensagem informativa | "Nenhuma locação registrada no sistema." | Aprovado |
| CT32 | Simular com 0 dias (RF05) | `7` → `ABC1D23` → `0` | Recusado | "A quantidade de dias deve ser maior que zero." | Aprovado |

## 3. Casos do bônus — interface gráfica e banco de dados

| ID | Cenário | Resultado esperado | Resultado observado | Situação |
|---|---|---|---|---|
| CT33 | Cadastrar veículo, cliente, locação e devolução pela interface | Mesmo comportamento do console | Moto R$ 100 × 7 dias = R$ 630,00 na prévia e no registro; veículo passou para "Locado" e voltou para "Disponível" após a devolução | Aprovado |
| CT34 | Mensagens de erro na interface | Mensagens da `RegraNegocioException` exibidas | Placa repetida, CPF repetido e devolução sem locação mostraram as mesmas mensagens do console | Aprovado |
| CT35 | Busca e filtros (RF03 e RF07) | Resultados filtrados | Busca "honda" = 2 veículos; filtro Motos = 4; filtro Encerradas correto | Aprovado |
| CT36 | 20 pedidos simultâneos para locar o mesmo carro | Apenas 1 aceito | 1 aceito e 19 recusados ("indisponível para locação") | Aprovado |
| CT37 | 10 cadastros simultâneos do mesmo CPF | Apenas 1 aceito | 1 aceito e 9 recusados | Aprovado |
| CT38 | Restrições do banco | Banco recusa dados inválidos mesmo fora do sistema | Inserção direta com diária negativa, CPF repetido ou cliente inexistente recusada pelo H2 (CHECK, UNIQUE e chave estrangeira) | Aprovado |
| CT39 | Nome com comando SQL (`Robert'); DROP TABLE cliente;--`) | Gravado como texto comum | Cliente gravado com esse nome; tabelas intactas (uso de `PreparedStatement`) | Aprovado |
| CT40 | Nome com código HTML (`<img src=x onerror=...>`) | Exibido como texto, sem executar | Texto exibido literalmente; nenhum script executado | Aprovado |
| CT41 | Consistência entre locações e disponibilidade no banco | Nenhum veículo com disponibilidade errada | Consulta SQL de conferência retornou 0 inconsistências | Aprovado |
| CT42 | Abrir o `MainWeb` duas vezes ao mesmo tempo | Segunda instância recusada com mensagem clara | "Não foi possível conectar ao banco de dados ... confira se outra instância não está aberta." | Aprovado |
| CT43 | Telas no celular (360 px) | Sem rolagem lateral | 6 de 7 telas corretas; o Simulador ficava mais largo que a tela por causa da tabela de preços. Corrigido em `web/css/style.css` (`minmax(0, 1fr)`) | Aprovado após correção |

## 4. Resumo

| Grupo | Casos | Aprovados |
|---|---|---|
| Obrigatórios (CT01–CT09) | 9 | 9 |
| Validações e regras (CT10–CT32) | 23 | 23 |
| Bônus: interface e banco (CT33–CT43) | 11 | 11 (CT43 após correção) |
| **Total** | **43** | **43** |

As limitações conhecidas estão na seção 8 do README.
