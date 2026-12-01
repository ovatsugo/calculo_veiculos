package entities;

import exceptions.RegraNegocioException;

public class Carro extends Veiculo {
	private static final double taxaFixa = 40.0;

    public Carro(String placa, String modelo, double valorDiaria) throws RegraNegocioException {
        super(placa, modelo, valorDiaria);
    }
    @Override
    public String getTipo() {
        return "Carro";
    }
    @Override
    public double calcularValorLocacao(int dias) throws RegraNegocioException {
       if(dias <= 0) {
    	   throw new RegraNegocioException("A quantidade de dias deve ser maior que zero!");
       }
       return (getValorDiaria() * dias) + taxaFixa; 
    }
}