package services;

import entities.Locacao;
import exceptions.RegraNegocioException;

public class DevolucaoVeiculos {
    private final java.util.List<Locacao> locacoes;
    public DevolucaoVeiculos(java.util.List<Locacao> locacoes) throws RegraNegocioException {
        if (locacoes == null) {
            throw new RegraNegocioException("A lista não pode ficar sem valor.");
        }
        this.locacoes = locacoes;
    }
    public Locacao devolver(String placa) throws RegraNegocioException {
        if (placa == null || placa.isBlank()) {
            throw new RegraNegocioException("A placa não pode estar com valores invalidos.");
        }
        placa = placa.trim().toUpperCase();
        for (Locacao l : locacoes) {
            if (l.isAtiva() && l.getVeiculo().getPlaca().equals(placa)) {
                l.encerrar();
                l.getVeiculo().marcarComoDisponivel();
                return l;
            }
        }
        throw new RegraNegocioException("Não foi encontrado uma locação ativa para esta placa " + placa + ".");
    }
}
