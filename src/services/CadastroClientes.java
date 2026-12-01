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
