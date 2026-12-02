package services;

import entities.Cliente;
import exceptions.RegraNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CadastroClientes {
    private final List<Cliente> clientes = new ArrayList<>();
    private int proximoId = 1;

    public Cliente cadastrar(String nome, String cpf) throws RegraNegocioException {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        for (Cliente c : clientes) {
            if (c.getCpf().equals(cpfNormalizado)) {
                throw new RegraNegocioException("Já existe um cliente cadastrado com este CPF.");
            }
        }
        Cliente novo = new Cliente(proximoId, nome, cpfNormalizado);
        clientes.add(novo);
        proximoId++;
        return novo;
    }

    // Recoloca na memória um cliente já gravado no banco, mantendo o mesmo identificador.
    public void restaurar(Cliente cliente) throws RegraNegocioException {
        if (cliente == null) {
            throw new RegraNegocioException("Cliente inválido.");
        }
        for (Cliente c : clientes) {
            if (c.getId() == cliente.getId() || c.getCpf().equals(cliente.getCpf())) {
                throw new RegraNegocioException("Cliente duplicado ao carregar o banco de dados.");
            }
        }
        clientes.add(cliente);
        if (cliente.getId() >= proximoId) {
            proximoId = cliente.getId() + 1;
        }
    }

    public Cliente buscarPorId(int id) throws RegraNegocioException {
        for (Cliente c : clientes) {
            if (c.getId() == id) {
                return c;
            }
        }
        throw new RegraNegocioException("Cliente não encontrado para o identificador " + id + ".");
    }

    public Cliente buscarPorCpf(String cpf) throws RegraNegocioException {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        for (Cliente c : clientes) {
            if (c.getCpf().equals(cpfNormalizado)) {
                return c;
            }
        }
        throw new RegraNegocioException("Cliente não encontrado para o CPF informado.");
    }

    public List<Cliente> listar() {
        return Collections.unmodifiableList(clientes);
    }
}
