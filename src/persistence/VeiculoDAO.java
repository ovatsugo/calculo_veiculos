package persistence;

import entities.Carro;
import entities.Moto;
import entities.Veiculo;
import exceptions.RegraNegocioException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso à tabela veiculo. Carro e Moto ficam na mesma tabela; a coluna "tipo"
 * decide qual subclasse é instanciada ao ler (o polimorfismo volta a funcionar
 * normalmente depois do carregamento).
 */
public class VeiculoDAO {
    private final Connection conexao;

    public VeiculoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Veiculo veiculo) throws SQLException {
        String sql = "INSERT INTO veiculo (placa, tipo, modelo, valor_diaria, disponivel) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, veiculo.getPlaca());
            ps.setString(2, veiculo instanceof Moto ? "MOTO" : "CARRO");
            ps.setString(3, veiculo.getModelo());
            ps.setBigDecimal(4, BigDecimal.valueOf(veiculo.getValorDiaria()));
            ps.setBoolean(5, veiculo.isDisponivel());
            ps.executeUpdate();
        }
    }

    public void atualizarDisponibilidade(String placa, boolean disponivel) throws SQLException {
        try (PreparedStatement ps = conexao.prepareStatement("UPDATE veiculo SET disponivel = ? WHERE placa = ?")) {
            ps.setBoolean(1, disponivel);
            ps.setString(2, placa);
            ps.executeUpdate();
        }
    }

    public List<Veiculo> listar() throws SQLException, RegraNegocioException {
        List<Veiculo> veiculos = new ArrayList<>();
        String sql = "SELECT placa, tipo, modelo, valor_diaria, disponivel FROM veiculo ORDER BY tipo, placa";
        try (PreparedStatement ps = conexao.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String placa = rs.getString("placa");
                String modelo = rs.getString("modelo");
                double diaria = rs.getBigDecimal("valor_diaria").doubleValue();
                Veiculo v = "MOTO".equals(rs.getString("tipo"))
                        ? new Moto(placa, modelo, diaria)
                        : new Carro(placa, modelo, diaria);
                if (!rs.getBoolean("disponivel")) {
                    v.marcarComoLocado();
                }
                veiculos.add(v);
            }
        }
        return veiculos;
    }
}
