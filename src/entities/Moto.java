package entities;

import exceptions.RegraNegocioException;

public class Moto extends Veiculo {
	private static final int diasParaDesconto = 7;
	private static final double desconto = 0.10;

    public Moto(String placa, String modelo, double valorDiaria) throws RegraNegocioException {
        super(placa, modelo, valorDiaria);
    }

    @Override
    public String getTipo() {
        return "Moto";
    }

    @Override
    public double calcularValorLocacao(int dias) throws RegraNegocioException {
       if(dias <= 0) {
    	   throw new RegraNegocioException("A quantidade de dias deve ser maior que zero!");
       }
       double total = getValorDiaria() * dias;
       if(dias >= diasParaDesconto) {
    	   total = total - (total*desconto);
       }
       return total;
    }
}