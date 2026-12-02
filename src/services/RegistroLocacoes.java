package services;

import entities.Cliente;
import entities.Locacao;
import exceptions.RegraNegocioException;
import entities.Veiculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RegistroLocacoes {
	private final CadastroClientes cadastroClientes;
	private final ConsultaVeiculos consultaVeiculos;
	private final List<Locacao> locacoes = new ArrayList<>();

	public RegistroLocacoes(CadastroClientes cadastroClientes, ConsultaVeiculos consultaVeiculos)
			throws RegraNegocioException {
		if (cadastroClientes == null || consultaVeiculos == null) {
			throw new RegraNegocioException("O registro de locações precisa dos cadastros de clientes e veículos.");
		}
		this.cadastroClientes = cadastroClientes;
		this.consultaVeiculos = consultaVeiculos;
	}

	public Locacao registrarLocacao(int idCliente, String placa, int dias) throws RegraNegocioException {
		Cliente cliente = cadastroClientes.buscarPorId(idCliente);
		Veiculo veiculo = consultaVeiculos.buscarPorPlaca(placa);
		
		if(!veiculo.isDisponivel()) {
			throw new RegraNegocioException("Veículo: "+veiculo.getPlaca()+" indisponível para locação.");
		}
		Locacao locacao = new Locacao(cliente, veiculo, dias); 
		veiculo.marcarComoLocado(); 
		locacoes.add(locacao); 
		return locacao;
	}

	// Recoloca na memória uma locação já gravada no banco (a disponibilidade do veículo vem do próprio banco).
	public void restaurar(Locacao locacao) throws RegraNegocioException {
		if (locacao == null) {
			throw new RegraNegocioException("Locação inválida.");
		}
		locacoes.add(locacao);
	}

	public List<Locacao> listar() {
        return Collections.unmodifiableList(locacoes);
    }
}
