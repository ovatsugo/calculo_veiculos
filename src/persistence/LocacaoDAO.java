package persistence;

import entities.Cliente;
import entities.Locacao;
import entities.Veiculo;
import exceptions.RegraNegocioException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Acesso à tabela locacao. */
public class LocacaoDAO {
    private final Connection conexao;

    public LocacaoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    /** Grava a locação e devolve o id gerado pelo banco. */
    public int inserir(Locacao locacao) throws SQLException {
        String sql = "INSERT INTO locacao (cliente_id, veiculo_placa, dias, valor_total, ativa, data_retirada) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, locacao.getCliente().getId());
            ps.setString(2, locacao.getVeiculo().getPlaca());
            ps.setInt(3, locacao.getDias());
            ps.setBigDecimal(4, BigDecimal.valueOf(locacao.getValorTotal()).setScale(2, RoundingMode.HALF_UP));
            ps.setBoolean(5, locacao.isAtiva());
            ps.setTimestamp(6, Timestamp.valueOf(locacao.getDataRetirada()));
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }
        }
        throw new SQLException("O banco não retornou o identificador da locação.");
    }

    public void encerrar(Locacao locacao) throws SQLException {
        String sql = "UPDATE locacao SET ativa = FALSE, data_devolucao = ? WHERE id = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(locacao.getDataDevolucao()));
            ps.setInt(2, locacao.getId());
            ps.executeUpdate();
        }
    }

    public List<Locacao> listar(Map<Integer, Cliente> clientes, Map<String, Veiculo> veiculos)
            throws SQLException, RegraNegocioException {
        List<Locacao> locacoes = new ArrayList<>();
        String sql = "SELECT id, cliente_id, veiculo_placa, dias, data_retirada, data_devolucao "
                + "FROM locacao ORDER BY id";
        try (PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = clientes.get(rs.getInt("cliente_id"));
                Veiculo veiculo = veiculos.get(rs.getString("veiculo_placa"));
                Timestamp devolucao = rs.getTimestamp("data_devolucao");
                Locacao l = new Locacao(cliente, veiculo, rs.getInt("dias"),
                        rs.getTimestamp("data_retirada").toLocalDateTime(),
                        devolucao == null ? null : devolucao.toLocalDateTime());
                l.setId(rs.getInt("id"));
                locacoes.add(l);
            }
        }
        return locacoes;
    }
}
