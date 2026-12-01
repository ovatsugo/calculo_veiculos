package entities;

import java.util.Collections;
import java.util.List;

public class ConsultaLocacoes {
    private final RegistroLocacoes registroLocacoes;

    public ConsultaLocacoes(RegistroLocacoes registroLocacoes) throws RegraNegocioException {
        if (registroLocacoes == null) {
            throw new RegraNegocioException("O registro de locações não pode ser nulo.");
        }
        this.registroLocacoes = registroLocacoes;
    }

    public List<Locacao> listarTodas() {
        return Collections.unmodifiableList(registroLocacoes.listar());
    }

    public String gerarRelatorioLocacoes() {
        List<Locacao> todas = registroLocacoes.listar();
        if (todas.isEmpty()) {
            return "Nenhuma locação registrada no sistema.";
        }
        String relatorio = "";
        for (int i = 0; i < todas.size(); i++) {
            Locacao l = todas.get(i);
            relatorio += "Locação #" + (i + 1) + "\n" + l.toString() + "\n\n";
        }
        return relatorio;
    }
}