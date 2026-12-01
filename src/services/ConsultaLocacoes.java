package services;

import entities.*;
import exceptions.RegraNegocioException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class ConsultaLocacoes {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final RegistroLocacoes registroLocacoes;

    public ConsultaLocacoes(RegistroLocacoes registroLocacoes) throws RegraNegocioException {
        if (registroLocacoes == null) {
            throw new RegraNegocioException("O registro de locações não pode ser nulo.");
        }
        this.registroLocacoes = registroLocacoes;
    }

    public List<Locacao> listarTodas() {
        return registroLocacoes.listar();
    }

    public List<Locacao> listarAtivas() {
        return filtrarPorSituacao(true);
    }

    public List<Locacao> listarEncerradas() {
        return filtrarPorSituacao(false);
    }

    public String gerarRelatorioLocacoes() {
        return montarRelatorio(listarTodas(), "Nenhuma locação registrada no sistema.");
    }

    public String gerarRelatorioAtivas() {
        return montarRelatorio(listarAtivas(), "Nenhuma locação ativa no momento.");
    }

    public String gerarRelatorioEncerradas() {
        return montarRelatorio(listarEncerradas(), "Nenhuma locação encerrada até o momento.");
    }

    private List<Locacao> filtrarPorSituacao(boolean ativa) {
        List<Locacao> filtradas = new ArrayList<>();
        for (Locacao locacao : registroLocacoes.listar()) {
            if (locacao.isAtiva() == ativa) {
                filtradas.add(locacao);
            }
        }
        return filtradas;
    }

    private String montarRelatorio(List<Locacao> locacoes, String mensagemVazia) {
        if (locacoes.isEmpty()) {
            return mensagemVazia;
        }
        StringBuilder relatorio = new StringBuilder();
        for (int i = 0; i < locacoes.size(); i++) {
            relatorio.append("Locação #").append(i + 1).append(System.lineSeparator())
                    .append(formatarLocacao(locacoes.get(i))).append(System.lineSeparator())
                    .append(System.lineSeparator());
        }
        return relatorio.toString();
    }

    private String formatarLocacao(Locacao locacao) {
        Cliente cliente = locacao.getCliente();
        Veiculo veiculo = locacao.getVeiculo();
        String situacao = locacao.isAtiva() ? "Ativa" : "Encerrada";

        return String.format(PT_BR,
                "Cliente: %s (ID %d)%n"
                        + "Veículo: %s %s - Placa %s%n"
                        + "Dias contratados: %d%n"
                        + "Valor total: R$ %,.2f%n"
                        + "Situação: %s",
                cliente.getNome(), cliente.getId(),
                veiculo.getTipo(), veiculo.getModelo(), veiculo.getPlaca(),
                locacao.getDias(),
                locacao.getValorTotal(),
                situacao);
    }
}
