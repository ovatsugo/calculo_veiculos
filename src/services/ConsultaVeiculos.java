package services;

import exceptions.RegraNegocioException;
import entities.Veiculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConsultaVeiculos {
    private final List<Veiculo> veiculos;

    public ConsultaVeiculos(List<Veiculo> veiculos) throws RegraNegocioException {
        if (veiculos == null) {
            throw new RegraNegocioException("A lista de veículos não pode ser nula.");
        }
        this.veiculos = veiculos;
    }

    public List<Veiculo> listar() {
        return Collections.unmodifiableList(veiculos);
    }

    public List<Veiculo> listarDisponiveis() {
        List<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.isDisponivel()) {
                disponiveis.add(v);
            }
        }
        return disponiveis;
    }

    public Veiculo buscarPorPlaca(String placa) throws RegraNegocioException {
        if (placa == null || placa.isBlank()) {
            throw new RegraNegocioException("A placa não pode ser vazia.");
        }
        String placaNormalizada = placa.trim().toUpperCase();
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equals(placaNormalizada)) {
                return v;
            }
        }
        throw new RegraNegocioException("Veículo não encontrado para a placa " + placaNormalizada + ".");
    }

    public boolean verificarDisponibilidade(String placa) throws RegraNegocioException {
        return buscarPorPlaca(placa).isDisponivel();
    }
}
