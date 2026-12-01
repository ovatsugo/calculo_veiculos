package entities;

import exceptions.RegraNegocioException;

public class Locacao {
	private final Cliente cliente;
	private final Veiculo veiculo;
	private final int dias;
	private final double valorTotal;
	private boolean ativa;

	public Locacao(Cliente cliente, Veiculo veiculo, int dias) throws RegraNegocioException {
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
		this.ativa = true;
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
	}

	@Override
	public String toString() {
		return "Situação: " + (ativa ? "Ativa" : "Encerrada") + "\nCliente: " + cliente.getNome() + "\nVeículo: "
				+ veiculo.getPlaca() + "\nDias: " + dias + "\nTotal: R$ " + String.format("%.2f", valorTotal);
	}
}
