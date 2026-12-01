package entities;

public class Moto extends Veiculo {

    public Moto(String placa, String modelo, double valorDiaria) throws RegraNegocioException {
        super(placa, modelo, valorDiaria);
    }

    @Override
    public String getTipo() {
        return "Moto";
    }

    @Override
    public double calcularValorLocacao(int dias) throws RegraNegocioException {
        throw new UnsupportedOperationException("RF05: cálculo de moto ainda não implementado.");
    }
}