package entities;

import exceptions.RegraNegocioException;

import java.time.LocalDateTime;

public class Locacao {
	private final Cliente cliente;
	private final Veiculo veiculo;
	private final int dias;
	private final double valorTotal;
	private boolean ativa;
	// Campos usados pela persistência (bônus JDBC) e pela interface gráfica.
	private int id;
	private final LocalDateTime dataRetirada;
	private LocalDateTime dataDevolucao;

	public Locacao(Cliente cliente, Veiculo veiculo, int dias) throws RegraNegocioException {
		this(cliente, veiculo, dias, LocalDateTime.now(), null);
	}

	// Construtor usado ao recuperar uma locação gravada no banco de dados.
	public Locacao(Cliente cliente, Veiculo veiculo, int dias, LocalDateTime dataRetirada,
			LocalDateTime dataDevolucao) throws RegraNegocioException {
		if (cliente == null) {
			throw new RegraNegocioException("A locação precisa de um cliente.");
		}
		if (veiculo == null) {
			throw new RegraNegocioException("A locação precisa de um veículo.");
		}
		if (dias <= 0) {
			throw new RegraNegocioException("A quantidade de dias deve ser maior que zero.");
		}
		this.cliente = cliente;
		this.veiculo = veiculo;
		this.dias = dias;
		this.valorTotal = veiculo.calcularValorLocacao(dias);
		this.dataRetirada = dataRetirada != null ? dataRetirada : LocalDateTime.now();
		this.dataDevolucao = dataDevolucao;
		this.ativa = dataDevolucao == null;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) throws RegraNegocioException {
		if (id <= 0) {
			throw new RegraNegocioException("O identificador da locação deve ser maior que zero.");
		}
		this.id = id;
	}

	public LocalDateTime getDataRetirada() {
		return dataRetirada;
	}

	public LocalDateTime getDataDevolucao() {
		return dataDevolucao;
	}

	public LocalDateTime getDataPrevistaDevolucao() {
		return dataRetirada.plusDays(dias);
	}

	public Cliente getCliente() {
		return cliente;
	}

	public Veiculo getVeiculo() {
		return veiculo;
	}

	public int getDias() {
		return dias;
	}

	public double getValorTotal() {
		return valorTotal;
	}

	public boolean isAtiva() {
		return ativa;
	}

	public void encerrar() throws RegraNegocioException {
		if (!ativa) {
			throw new RegraNegocioException("Esta locação já foi encerrada.");
		}
		ativa = false;
		dataDevolucao = LocalDateTime.now();
	}

	@Override
	public String toString() {
		return "Situação: " + (ativa ? "Ativa" : "Encerrada") + "\nCliente: " + cliente.getNome() + "\nVeículo: "
				+ veiculo.getPlaca() + "\nDias: " + dias + "\nTotal: R$ " + String.format("%.2f", valorTotal);
	}
}
