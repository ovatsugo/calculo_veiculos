package services;

import entities.Carro;
import entities.Moto;
import exceptions.RegraNegocioException;
import entities.Veiculo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CadastroVeiculos {

    private final List<Veiculo> veiculos = new ArrayList<>();

    public void cadastrar(Veiculo veiculo) throws RegraNegocioException {
        if (veiculo == null) {
            throw new RegraNegocioException("Veículo inválido.");
        }
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equals(veiculo.getPlaca())) {
                throw new RegraNegocioException(
                        "Já existe veículo cadastrado com a placa " + veiculo.getPlaca() + ".");
            }
        }
        veiculos.add(veiculo);
    }

    public Carro cadastrarCarro(String placa, String modelo, double valorDiaria)
            throws RegraNegocioException {
        Carro carro = new Carro(placa, modelo, valorDiaria);
        cadastrar(carro);
        return carro;
    }

    public Moto cadastrarMoto(String placa, String modelo, double valorDiaria)
            throws RegraNegocioException {
        Moto moto = new Moto(placa, modelo, valorDiaria);
        cadastrar(moto);
        return moto;
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }
}