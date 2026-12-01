package entities;

import exceptions.RegraNegocioException;

public abstract class Veiculo implements Locavel {
    private final String placa;
    private String modelo;
    private double valorDiaria;
    private boolean disponivel;

    protected Veiculo(String placa, String modelo, double valorDiaria) throws RegraNegocioException {
        if (placa == null || placa.isBlank()) {
            throw new RegraNegocioException("A placa não pode ser vazia.");
        }
        this.placa = placa.trim().toUpperCase();
        setModelo(modelo);
        setValorDiaria(valorDiaria);
        this.disponivel = true;
    }

    public String getPlaca() {
        return placa;
    }

    public String getModelo() {
        return modelo;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setModelo(String modelo) throws RegraNegocioException {
        if (modelo == null || modelo.isBlank()) {
            throw new RegraNegocioException("O modelo não pode ser vazio.");
        }
        this.modelo = modelo.trim();
    }

    public void setValorDiaria(double valorDiaria) throws RegraNegocioException {
        if (Double.isNaN(valorDiaria) || valorDiaria <= 0) {
            throw new RegraNegocioException("A diária deve ser maior que zero.");
        }
        this.valorDiaria = valorDiaria;
    }

    public abstract String getTipo();

    @Override
    public String toString() {
        return String.format("[%s] Placa: %s | Modelo: %s | Diária: R$ %.2f | %s",
                getTipo(), placa, modelo, valorDiaria, disponivel ? "Disponível" : "Locado");
    }
    
    public void marcarComoLocado() throws RegraNegocioException {
        if (!disponivel) {
            throw new RegraNegocioException("Veículo indisponível para locação.");
        }
        disponivel = false;
    }

    public void marcarComoDisponivel() {
        disponivel = true;
    }

}

