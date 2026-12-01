package entities;

import exceptions.RegraNegocioException;

public interface Locavel {
    double calcularValorLocacao(int dias) throws RegraNegocioException;
}
