package entities;

public class Carro extends Veiculo {

    public Carro(String placa, String modelo, double valorDiaria) throws RegraNegocioException {
        super(placa, modelo, valorDiaria);
    }
    @Override
    public String getTipo() {
        return "Carro";
    }
    @Override
    public double calcularValorLocacao(int dias) throws RegraNegocioException {
        throw new UnsupportedOperationException("RF05: cálculo de carro ainda não implementado.");
    }
}