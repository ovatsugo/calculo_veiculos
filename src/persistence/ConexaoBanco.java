package persistence;

import exceptions.RegraNegocioException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Abre a conexão JDBC com o banco H2 embutido e cria as tabelas a partir de
 * database/schema.sql. Os dados ficam no arquivo database/locadora.mv.db e
 * permanecem entre execuções.
 *
 * A URL pode ser trocada sem recompilar com -Ddb.url=..., -Ddb.usuario=... e -Ddb.senha=...
 */
public class ConexaoBanco implements AutoCloseable {
    public static final String URL_PADRAO = "jdbc:h2:./database/locadora";
    private static final Path SCRIPT_ESQUEMA = Path.of("database", "schema.sql");

    private final Connection conexao;

    public ConexaoBanco() throws RegraNegocioException {
        this(System.getProperty("db.url", URL_PADRAO),
                System.getProperty("db.usuario", "sa"),
                System.getProperty("db.senha", ""));
    }

    public ConexaoBanco(String url, String usuario, String senha) throws RegraNegocioException {
        try {
            this.conexao = DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new RegraNegocioException("Não foi possível conectar ao banco de dados (" + e.getMessage()
                    + "). Confira se lib/h2-2.3.232.jar está no classpath e se outra instância não está aberta.");
        }
        criarTabelas();
    }

    public Connection getConexao() {
        return conexao;
    }

    private void criarTabelas() throws RegraNegocioException {
        String script;
        try {
            script = Files.readString(SCRIPT_ESQUEMA, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RegraNegocioException("Arquivo " + SCRIPT_ESQUEMA.toAbsolutePath()
                    + " não encontrado. Execute a aplicação a partir da pasta raiz do projeto.");
        }
        StringBuilder semComentarios = new StringBuilder();
        for (String linha : script.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                semComentarios.append(linha).append('\n');
            }
        }
        try (Statement st = conexao.createStatement()) {
            for (String comando : semComentarios.toString().split(";")) {
                if (!comando.isBlank()) {
                    st.execute(comando);
                }
            }
        } catch (SQLException e) {
            throw new RegraNegocioException("Erro ao criar as tabelas do banco: " + e.getMessage());
        }
    }

    @Override
    public void close() {
        try {
            conexao.close();
        } catch (SQLException e) {
            System.out.println("Aviso: falha ao fechar o banco de dados: " + e.getMessage());
        }
    }
}
