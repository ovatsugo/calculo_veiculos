package persistence;

import entities.Cliente;
import exceptions.RegraNegocioException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acesso à tabela cliente. */
public class ClienteDAO {
    private final Connection conexao;

    public ClienteDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public void inserir(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (id, nome, cpf) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, cliente.getId());
            ps.setString(2, cliente.getNome());
            ps.setString(3, cliente.getCpf());
            ps.executeUpdate();
        }
    }

    public List<Cliente> listar() throws SQLException, RegraNegocioException {
        List<Cliente> clientes = new ArrayList<>();
        try (PreparedStatement ps = conexao.prepareStatement("SELECT id, nome, cpf FROM cliente ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id"), rs.getString("nome"), rs.getString("cpf")));
            }
        }
        return clientes;
    }
}
