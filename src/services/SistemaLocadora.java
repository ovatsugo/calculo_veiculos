package services;

import entities.Cliente;
import entities.Locacao;
import entities.Locavel;
import entities.Veiculo;
import exceptions.RegraNegocioException;
import persistence.ClienteDAO;
import persistence.ConexaoBanco;
import persistence.LocacaoDAO;
import persistence.VeiculoDAO;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fachada usada pela interface gráfica (bônus). Reaproveita os serviços do
 * grupo (CadastroVeiculos, CadastroClientes, RegistroLocacoes,
 * DevolucaoVeiculos, ConsultaVeiculos e ConsultaLocacoes), que continuam
 * validando todas as regras de negócio, e grava cada operação no banco.
 *
 * Fluxo de cada operação: 1) regra de negócio em memória; 2) gravação no banco
 * em transação. Se o banco falhar, a transação é desfeita e a memória é
 * recarregada do banco, para que os dois nunca fiquem diferentes.
 */
public class SistemaLocadora {
    private final ConexaoBanco banco;
    private final ClienteDAO clienteDAO;
    private final VeiculoDAO veiculoDAO;
    private final LocacaoDAO locacaoDAO;

    private CadastroClientes cadastroClientes;
    private CadastroVeiculos cadastroVeiculos;
    private ConsultaVeiculos consultaVeiculos;
    private RegistroLocacoes registroLocacoes;
    private DevolucaoVeiculos devolucaoVeiculos;
    private ConsultaLocacoes consultaLocacoes;

    public SistemaLocadora(ConexaoBanco banco) throws RegraNegocioException {
        if (banco == null) {
            throw new RegraNegocioException("O sistema precisa de uma conexão com o banco de dados.");
        }
        this.banco = banco;
        Connection c = banco.getConexao();
        this.clienteDAO = new ClienteDAO(c);
        this.veiculoDAO = new VeiculoDAO(c);
        this.locacaoDAO = new LocacaoDAO(c);
        carregarDoBanco();
    }

    /** Monta os serviços em memória a partir do que está gravado no banco. */
    private void carregarDoBanco() throws RegraNegocioException {
        cadastroClientes = new CadastroClientes();
        cadastroVeiculos = new CadastroVeiculos();
        consultaVeiculos = new ConsultaVeiculos(cadastroVeiculos.getVeiculos());
        registroLocacoes = new RegistroLocacoes(cadastroClientes, consultaVeiculos);
        devolucaoVeiculos = new DevolucaoVeiculos(registroLocacoes.listar());
        consultaLocacoes = new ConsultaLocacoes(registroLocacoes);
        try {
            Map<Integer, Cliente> clientesPorId = new HashMap<>();
            for (Cliente c : clienteDAO.listar()) {
                cadastroClientes.restaurar(c);
                clientesPorId.put(c.getId(), c);
            }
            Map<String, Veiculo> veiculosPorPlaca = new HashMap<>();
            for (Veiculo v : veiculoDAO.listar()) {
                cadastroVeiculos.cadastrar(v);
                veiculosPorPlaca.put(v.getPlaca(), v);
            }
            for (Locacao l : locacaoDAO.listar(clientesPorId, veiculosPorPlaca)) {
                registroLocacoes.restaurar(l);
            }
        } catch (SQLException e) {
            throw new RegraNegocioException("Erro ao ler o banco de dados: " + e.getMessage());
        }
    }

    // ---------------- Operações (RF01 a RF07) ----------------

    public synchronized Veiculo cadastrarVeiculo(String tipo, String placa, String modelo, double valorDiaria)
            throws RegraNegocioException {
        Veiculo veiculo;
        if ("CARRO".equalsIgnoreCase(tipo)) {
            veiculo = cadastroVeiculos.cadastrarCarro(placa, modelo, valorDiaria);
        } else if ("MOTO".equalsIgnoreCase(tipo)) {
            veiculo = cadastroVeiculos.cadastrarMoto(placa, modelo, valorDiaria);
        } else {
            throw new RegraNegocioException("Tipo inválido. Escolha Carro ou Moto.");
        }
        gravar(() -> veiculoDAO.inserir(veiculo));
        return veiculo;
    }

    public synchronized Cliente cadastrarCliente(String nome, String cpf) throws RegraNegocioException {
        Cliente cliente = cadastroClientes.cadastrar(nome, cpf);
        gravar(() -> clienteDAO.inserir(cliente));
        return cliente;
    }

    public synchronized Locacao registrarLocacao(int idCliente, String placa, int dias) throws RegraNegocioException {
        Locacao locacao = registroLocacoes.registrarLocacao(idCliente, placa, dias);
        gravar(() -> {
            locacao.setId(locacaoDAO.inserir(locacao));
            veiculoDAO.atualizarDisponibilidade(locacao.getVeiculo().getPlaca(), false);
        });
        return locacao;
    }

    public synchronized Locacao devolver(String placa) throws RegraNegocioException {
        Locacao locacao = devolucaoVeiculos.devolver(placa);
        gravar(() -> {
            locacaoDAO.encerrar(locacao);
            veiculoDAO.atualizarDisponibilidade(locacao.getVeiculo().getPlaca(), true);
        });
        return locacao;
    }

    /** RF05: o cálculo é feito pela própria classe do veículo, chamado pela interface Locavel. */
    public synchronized double simular(String placa, int dias) throws RegraNegocioException {
        Locavel locavel = consultaVeiculos.buscarPorPlaca(placa);
        return locavel.calcularValorLocacao(dias);
    }

    public synchronized int carregarDadosExemplo() {
        int inseridos = 0;
        String[][] clientes = {
                {"Maria Silva", "123.456.789-09"}, {"João Souza", "987.654.321-00"},
                {"Ana Beatriz Lima", "456.123.789-55"}, {"Carlos Eduardo Rocha", "321.654.987-11"}};
        for (String[] c : clientes) {
            try {
                cadastrarCliente(c[0], c[1]);
                inseridos++;
            } catch (RegraNegocioException e) {
                // já existe: ignora
            }
        }
        Object[][] veiculos = {
                {"CARRO", "ABC1D23", "Chevrolet Onix", 100.0}, {"CARRO", "BRA2E19", "Hyundai HB20", 110.0},
                {"CARRO", "PEG4F56", "Jeep Compass", 260.0}, {"CARRO", "GRN7H21", "Fiat Pulse", 140.0},
                {"MOTO", "XYZ9K88", "Honda CG 160", 50.0}, {"MOTO", "MTO3J45", "Yamaha Fazer 250", 85.0},
                {"MOTO", "PCX1A50", "Honda PCX", 70.0}};
        for (Object[] v : veiculos) {
            try {
                cadastrarVeiculo((String) v[0], (String) v[1], (String) v[2], (Double) v[3]);
                inseridos++;
            } catch (RegraNegocioException e) {
                // já existe: ignora
            }
        }
        return inseridos;
    }

    // ---------------- Consultas ----------------

    public synchronized List<Veiculo> listarVeiculos() {
        return List.copyOf(consultaVeiculos.listar());
    }

    public synchronized List<Veiculo> listarVeiculosDisponiveis() {
        return List.copyOf(consultaVeiculos.listarDisponiveis());
    }

    public synchronized Veiculo buscarVeiculo(String placa) throws RegraNegocioException {
        return consultaVeiculos.buscarPorPlaca(placa);
    }

    public synchronized List<Cliente> listarClientes() {
        return List.copyOf(cadastroClientes.listar());
    }

    public synchronized List<Locacao> listarLocacoes(String situacao) {
        if ("ativas".equalsIgnoreCase(situacao)) {
            return List.copyOf(consultaLocacoes.listarAtivas());
        }
        if ("encerradas".equalsIgnoreCase(situacao)) {
            return List.copyOf(consultaLocacoes.listarEncerradas());
        }
        return List.copyOf(consultaLocacoes.listarTodas());
    }

    // ---------------- Transação ----------------

    @FunctionalInterface
    private interface OperacaoBanco {
        void executar() throws SQLException, RegraNegocioException;
    }

    private void gravar(OperacaoBanco operacao) throws RegraNegocioException {
        Connection c = banco.getConexao();
        try {
            c.setAutoCommit(false);
            operacao.executar();
            c.commit();
        } catch (SQLException | RegraNegocioException e) {
            try {
                c.rollback();
            } catch (SQLException ignorada) {
                // a recarga abaixo resolve o estado em memória
            }
            carregarDoBanco();
            throw new RegraNegocioException("Falha ao gravar no banco de dados: " + e.getMessage());
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignorada) {
                // conexão encerrada
            }
        }
    }
}
