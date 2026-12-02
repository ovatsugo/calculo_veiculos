# Casos de verificação funcional

Registrar dados fictícios, procedimento, resultado esperado, resultado observado e situação. Abaixo estão **cenários sugeridos**, não resultados já comprovados.

| ID | Cenário | Resultado esperado | Resultado observado | Situação |
|---|---|---|---|---|
| CT01 | Cadastrar veículo com placa inédita | Cadastro aceito | [preencher] | [pendente] |
| CT02 | Cadastrar dois veículos com mesma placa | Segunda tentativa recusada | [preencher] | [pendente] |
| CT03 | Locar carro por 2 dias com diária de R$ 100 | Total de R$ 240 | [preencher] | [pendente] |
| CT04 | Locar motocicleta por 7 dias com diária de R$ 100 | Total de R$ 630 | [preencher] | [pendente] |
| CT05 | Locar veículo já indisponível | Operação recusada e estado preservado | [preencher] | [pendente] |
| CT06 | Informar 0 dias para locação | Operação recusada com mensagem clara | [preencher] | [pendente] |
| CT07 | Devolver veículo de locação ativa | Locação encerrada e veículo disponível | [preencher] | [pendente] |
| CT08 | Devolver veículo sem locação ativa | Operação recusada | [preencher] | [pendente] |
| CT09 | Reiniciar aplicativo após cadastrar dados (somente bônus JDBC) | Dados persistidos recuperados | Após fechar e abrir o `MainWeb`, clientes, veículos, locações e disponibilidade foram recuperados do banco H2 | Aprovado |

**Observação:** os valores indicados em CT03 e CT04 são dados fictícios de teste que aplicam as fórmulas do enunciado.
