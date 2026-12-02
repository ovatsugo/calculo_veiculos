package application;

import java.util.Scanner;
import java.util.List;

import entities.Veiculo;
import services.CadastroClientes;
import services.CadastroVeiculos;
import entities.Cliente;
import services.ConsultaVeiculos;
import services.ConsultaLocacoes;
import services.DevolucaoVeiculos;
import entities.Locacao;
import entities.Locavel;
import services.RegistroLocacoes;
import exceptions.RegraNegocioException;

public class Main {

	public static void main(String[] args) throws RegraNegocioException {
		Scanner sc = new Scanner(System.in);

		CadastroClientes cadastroClientes = new CadastroClientes();
		CadastroVeiculos cadastroVeiculos = new CadastroVeiculos();
		ConsultaVeiculos consultaVeiculos = new ConsultaVeiculos(cadastroVeiculos.getVeiculos());
		RegistroLocacoes registroLocacoes = new RegistroLocacoes(cadastroClientes, consultaVeiculos);
		DevolucaoVeiculos devolucaoVeiculos = new DevolucaoVeiculos(registroLocacoes.listar());

		int opcao = 0;

		do {
			exibirMenu();
			try {
				opcao = lerInteiro(sc, "Escolha uma opção: ");

				switch (opcao) {
					case 1:
						opcaoCadastrarVeiculo(sc, cadastroVeiculos);
						break;
					case 2:
						opcaoCadastrarCliente(sc, cadastroClientes);
						break;
					case 3:
						opcaoConsultarVeiculos(sc, consultaVeiculos);
						break;
					case 4:
						opcaoRegistrarLocacao(sc, cadastroClientes, consultaVeiculos, registroLocacoes);
						break;
					case 5:
						opcaoDevolverVeiculo(sc, devolucaoVeiculos);
						break;
					case 6:
						opcaoConsultarLocacoes(sc, registroLocacoes);
						break;
					case 7:
						opcaoSimularValor(sc, consultaVeiculos);
						break;
					case 8:
						carregarDadosExemplo(cadastroClientes, cadastroVeiculos);
						break;
					case 0:
						System.out.println("Encerrando o sistema. Até logo!");
						break;
					default:
						System.out.println("Opção inválida. Escolha um número do menu.");
				}
			} catch (RegraNegocioException e) {
				System.out.println("Erro: " + e.getMessage());
			}
		} while (opcao != 0);

		sc.close();

	}

	private static void exibirMenu() {
		System.out.println();
		System.out.println("===== SISTEMA DE LOCAÇÃO DE VEÍCULOS =====");
		System.out.println("1 - Cadastrar veículo (carro/moto)      [RF01]");
		System.out.println("2 - Cadastrar cliente                   [RF02]");
		System.out.println("3 - Consultar veículos                  [RF03]");
		System.out.println("4 - Registrar locação                   [RF04]");
		System.out.println("5 - Devolver veículo                    [RF06]");
		System.out.println("6 - Consultar locações                  [RF07]");
		System.out.println("7 - Simular valor de locação            [RF05]");
		System.out.println("8 - Carregar dados de exemplo (teste)");
		System.out.println("0 - Sair");
		System.out.println("==========================================");
	}

	private static void opcaoRegistrarLocacao(Scanner sc, CadastroClientes cadastroClientes,
											  ConsultaVeiculos consultaVeiculos, RegistroLocacoes registroLocacoes) {

		System.out.println("\n--- Registrar locação ---");
		try {
			List<Cliente> clientes = cadastroClientes.listar();
			if (clientes.isEmpty()) {
				throw new RegraNegocioException("Não há clientes cadastrados. Cadastre um cliente antes de locar.");
			}
			List<Veiculo> disponiveis = consultaVeiculos.listarDisponiveis();
			if (disponiveis.isEmpty()) {
				throw new RegraNegocioException("Não há veículos disponíveis no momento.");
			}

			System.out.println("Clientes cadastrados:");
			for (Cliente c : clientes) {
				System.out.println("  " + c);
			}
			System.out.println("Veículos disponíveis:");
			for (Veiculo v : disponiveis) {
				System.out.println("  " + v);
			}
			System.out.println();

			int idCliente = lerInteiro(sc, "ID do cliente: ");
			String placa = lerTexto(sc, "Placa do veículo: ");
			int dias = lerInteiro(sc, "Quantidade de dias: ");

			Locacao locacao = registroLocacoes.registrarLocacao(idCliente, placa, dias);

			System.out.println("\nLocação registrada com sucesso!");
			System.out.println(locacao);
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível registrar a locação: " + e.getMessage());
		}
	}

	private static void opcaoSimularValor(Scanner sc, ConsultaVeiculos consultaVeiculos) {
		System.out.println("\n--- Simular valor de locação ---");
		try {
			String placa = lerTexto(sc, "Placa do veículo: ");
			Veiculo veiculo = consultaVeiculos.buscarPorPlaca(placa);
			int dias = lerInteiro(sc, "Quantidade de dias: ");

			Locavel locavel = veiculo;
			double valor = locavel.calcularValorLocacao(dias);

			System.out.printf("%s %s por %d dia(s): R$ %.2f%n", veiculo.getTipo(), veiculo.getPlaca(), dias, valor);
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível simular: " + e.getMessage());
		}
	}

	private static void opcaoCadastrarVeiculo(Scanner sc, CadastroVeiculos cadastroVeiculos) {
		System.out.println("\n--- Cadastrar veículo ---");
		try {
			System.out.println("1 - Carro");
			System.out.println("2 - Moto");
			int tipo = lerInteiro(sc, "Tipo do veículo: ");
			if (tipo != 1 && tipo != 2) {
				throw new RegraNegocioException("Tipo inválido. Escolha 1 (Carro) ou 2 (Moto).");
			}

			String placa = lerTexto(sc, "Placa: ");
			String modelo = lerTexto(sc, "Modelo: ");
			double valorDiaria = lerDecimal(sc, "Valor da diária (R$): ");

			Veiculo veiculo;
			if (tipo == 1) {
				veiculo = cadastroVeiculos.cadastrarCarro(placa, modelo, valorDiaria);
			} else {
				veiculo = cadastroVeiculos.cadastrarMoto(placa, modelo, valorDiaria);
			}

			System.out.println("\nVeículo cadastrado com sucesso!");
			System.out.println(veiculo);
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível cadastrar o veículo: " + e.getMessage());
		}
	}

	private static void opcaoCadastrarCliente(Scanner sc, CadastroClientes cadastroClientes) {
		System.out.println("\n--- Cadastrar cliente ---");
		try {
			String nome = lerTexto(sc, "Nome: ");
			String cpf = lerTexto(sc, "CPF (somente números ou 000.000.000-00): ");

			Cliente cliente = cadastroClientes.cadastrar(nome, cpf);

			System.out.println("\nCliente cadastrado com sucesso!");
			System.out.println(cliente);
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível cadastrar o cliente: " + e.getMessage());
		}
	}

	private static void opcaoConsultarVeiculos(Scanner sc, ConsultaVeiculos consultaVeiculos) {
		System.out.println("\n--- Consultar veículos ---");
		try {
			System.out.println("1 - Listar todos os veículos");
			System.out.println("2 - Listar veículos disponíveis");
			System.out.println("3 - Consultar veículo por placa");
			System.out.println("4 - Verificar disponibilidade por placa");
			System.out.println("0 - Voltar");
			int escolha = lerInteiro(sc, "Escolha uma consulta: ");

			switch (escolha) {
				case 1:
					List<Veiculo> todos = consultaVeiculos.listar();
					if (todos.isEmpty()) {
						System.out.println("Nenhum veículo cadastrado.");
					}
					for (Veiculo v : todos) {
						System.out.println("  " + v);
					}
					break;
				case 2:
					List<Veiculo> disponiveis = consultaVeiculos.listarDisponiveis();
					if (disponiveis.isEmpty()) {
						System.out.println("Nenhum veículo disponível no momento.");
					}
					for (Veiculo v : disponiveis) {
						System.out.println("  " + v);
					}
					break;
				case 3:
					String placaBusca = lerTexto(sc, "Placa: ");
					System.out.println(consultaVeiculos.buscarPorPlaca(placaBusca));
					break;
				case 4:
					String placaVerificacao = lerTexto(sc, "Placa: ");
					boolean disponivel = consultaVeiculos.verificarDisponibilidade(placaVerificacao);
					System.out.println("O veículo " + placaVerificacao.trim().toUpperCase() + " está "
							+ (disponivel ? "disponível." : "locado."));
					break;
				case 0:
					break;
				default:
					System.out.println("Opção inválida. Escolha um número do submenu.");
			}
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível consultar: " + e.getMessage());
		}
	}

	private static void opcaoDevolverVeiculo(Scanner sc, DevolucaoVeiculos devolucaoVeiculos) {
		System.out.println("\n--- Devolver veículo ---");
		try {
			String placa = lerTexto(sc, "Placa do veículo: ");
			Locacao encerrada = devolucaoVeiculos.devolver(placa);

			System.out.println("\nDevolução registrada com sucesso!");
			System.out.println(encerrada);
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível devolver o veículo: " + e.getMessage());
		}
	}

	private static void opcaoConsultarLocacoes(Scanner sc, RegistroLocacoes registroLocacoes) {
		try {
			ConsultaLocacoes consultaLocacoes = new ConsultaLocacoes(registroLocacoes);
			new MenuConsultaLocacoes(consultaLocacoes, sc).exibir();
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível consultar as locações: " + e.getMessage());
		}
	}

	private static void carregarDadosExemplo(CadastroClientes cadastroClientes, CadastroVeiculos cadastroVeiculos) {
		try {
			cadastroClientes.cadastrar("Maria Silva", "123.456.789-09");
			cadastroClientes.cadastrar("João Souza", "987.654.321-00");
			cadastroVeiculos.cadastrarCarro("ABC1D23", "Onix", 100.0);
			cadastroVeiculos.cadastrarMoto("XYZ9K88", "CG 160", 50.0);
			System.out.println("Dados de exemplo carregados: 2 clientes, 1 carro e 1 moto.");
		} catch (RegraNegocioException e) {
			System.out.println("Não foi possível carregar os dados de exemplo: " + e.getMessage());
		}
	}

	// Métodos de leitura (compartilhados: todos podem reutilizar)

	public static String lerTexto(Scanner sc, String mensagem) {
		System.out.print(mensagem);
		return sc.nextLine();
	}

	public static int lerInteiro(Scanner sc, String mensagem) throws RegraNegocioException {
		System.out.print(mensagem);
		String entrada = sc.nextLine().trim();
		try {
			return Integer.parseInt(entrada);
		} catch (NumberFormatException e) {
			throw new RegraNegocioException("Entrada inválida: \"" + entrada + "\" não é um número inteiro.");
		}
	}

	public static double lerDecimal(Scanner sc, String mensagem) throws RegraNegocioException {
		System.out.print(mensagem);
		String entrada = sc.nextLine().trim();
		try {
			return Double.parseDouble(entrada.replace(',', '.'));
		} catch (NumberFormatException e) {
			throw new RegraNegocioException("Entrada inválida: \"" + entrada + "\" não é um número.");
		}
	}
}
