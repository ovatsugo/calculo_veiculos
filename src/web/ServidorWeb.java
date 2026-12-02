package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import entities.Cliente;
import entities.Locacao;
import entities.Veiculo;
import exceptions.RegraNegocioException;
import services.SistemaLocadora;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor HTTP da interface gráfica, feito com o servidor embutido no JDK
 * (com.sun.net.httpserver). Entrega as telas da pasta web/ e uma API JSON em
 * /api/... que chama a fachada SistemaLocadora. Só aceita conexões do próprio
 * computador (localhost).
 */
public class ServidorWeb {
    private static final Path PASTA_WEB = Path.of("web").toAbsolutePath().normalize();

    private final SistemaLocadora sistema;
    private final HttpServer servidor;

    public ServidorWeb(SistemaLocadora sistema, int porta) throws IOException {
        this.sistema = sistema;
        this.servidor = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), porta), 0);
        servidor.createContext("/api/", this::tratarApi);
        servidor.createContext("/", this::tratarArquivo);
    }

    public void iniciar() {
        servidor.start();
    }

    public void parar() {
        servidor.stop(0);
    }

    // =====================================================================
    // API
    // =====================================================================

    private void tratarApi(HttpExchange ex) throws IOException {
        String metodo = ex.getRequestMethod();
        String caminho = ex.getRequestURI().getPath();
        Map<String, String> query = lerQuery(ex.getRequestURI().getRawQuery());
        try {
            Object resposta;
            if (metodo.equals("GET") && caminho.equals("/api/resumo")) {
                resposta = resumo();
            } else if (metodo.equals("GET") && caminho.equals("/api/veiculos")) {
                List<Veiculo> lista = "disponiveis".equals(query.get("filtro"))
                        ? sistema.listarVeiculosDisponiveis() : sistema.listarVeiculos();
                resposta = mapearVeiculos(lista);
            } else if (metodo.equals("GET") && caminho.startsWith("/api/veiculos/")) {
                String placa = URLDecoder.decode(caminho.substring("/api/veiculos/".length()), StandardCharsets.UTF_8);
                resposta = veiculo(sistema.buscarVeiculo(placa));
            } else if (metodo.equals("POST") && caminho.equals("/api/veiculos")) {
                Map<String, Object> corpo = Json.lerObjeto(lerCorpo(ex));
                Veiculo v = sistema.cadastrarVeiculo(texto(corpo, "tipo"), texto(corpo, "placa"),
                        texto(corpo, "modelo"), decimal(corpo, "valorDiaria"));
                enviar(ex, 201, veiculo(v));
                return;
            } else if (metodo.equals("GET") && caminho.equals("/api/clientes")) {
                resposta = mapearClientes();
            } else if (metodo.equals("POST") && caminho.equals("/api/clientes")) {
                Map<String, Object> corpo = Json.lerObjeto(lerCorpo(ex));
                Cliente c = sistema.cadastrarCliente(texto(corpo, "nome"), texto(corpo, "cpf"));
                enviar(ex, 201, cliente(c, List.of()));
                return;
            } else if (metodo.equals("GET") && caminho.equals("/api/locacoes")) {
                List<Map<String, Object>> lista = new ArrayList<>();
                for (Locacao l : sistema.listarLocacoes(query.getOrDefault("situacao", "todas"))) {
                    lista.add(locacao(l));
                }
                resposta = lista;
            } else if (metodo.equals("POST") && caminho.equals("/api/locacoes")) {
                Map<String, Object> corpo = Json.lerObjeto(lerCorpo(ex));
                Locacao l = sistema.registrarLocacao(inteiro(corpo, "idCliente"), texto(corpo, "placa"),
                        inteiro(corpo, "dias"));
                enviar(ex, 201, locacao(l));
                return;
            } else if (metodo.equals("POST") && caminho.equals("/api/devolucoes")) {
                Map<String, Object> corpo = Json.lerObjeto(lerCorpo(ex));
                resposta = locacao(sistema.devolver(texto(corpo, "placa")));
            } else if (metodo.equals("GET") && caminho.equals("/api/simulacao")) {
                resposta = simulacao(query.get("placa"), converterInteiro(query.get("dias"), "dias"));
            } else if (metodo.equals("POST") && caminho.equals("/api/exemplo")) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("inseridos", sistema.carregarDadosExemplo());
                resposta = r;
            } else {
                enviar(ex, 404, erro("Rota não encontrada: " + metodo + " " + caminho));
                return;
            }
            enviar(ex, 200, resposta);
        } catch (RegraNegocioException e) {
            enviar(ex, 400, erro(e.getMessage()));
        } catch (RuntimeException e) {
            enviar(ex, 500, erro("Erro inesperado: " + e.getMessage()));
        }
    }

    private Map<String, Object> resumo() {
        List<Veiculo> veiculos = sistema.listarVeiculos();
        int disponiveis = 0;
        int carros = 0;
        for (Veiculo v : veiculos) {
            if (v.isDisponivel()) {
                disponiveis++;
            }
            if ("Carro".equals(v.getTipo())) {
                carros++;
            }
        }
        double receitaTotal = 0;
        double receitaAberta = 0;
        int ativas = 0;
        List<Locacao> locacoes = sistema.listarLocacoes("todas");
        for (Locacao l : locacoes) {
            receitaTotal += l.getValorTotal();
            if (l.isAtiva()) {
                ativas++;
                receitaAberta += l.getValorTotal();
            }
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalVeiculos", veiculos.size());
        r.put("disponiveis", disponiveis);
        r.put("locados", veiculos.size() - disponiveis);
        r.put("carros", carros);
        r.put("motos", veiculos.size() - carros);
        r.put("clientes", sistema.listarClientes().size());
        r.put("locacoes", locacoes.size());
        r.put("locacoesAtivas", ativas);
        r.put("locacoesEncerradas", locacoes.size() - ativas);
        r.put("receitaTotal", arredondar(receitaTotal));
        r.put("receitaEmAberto", arredondar(receitaAberta));
        return r;
    }

    private Map<String, Object> simulacao(String placa, int dias) throws RegraNegocioException {
        Veiculo v = sistema.buscarVeiculo(placa);
        double valor = sistema.simular(placa, dias);
        double subtotal = v.getValorDiaria() * dias;
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("veiculo", veiculo(v));
        r.put("dias", dias);
        r.put("subtotal", arredondar(subtotal));
        r.put("ajuste", arredondar(valor - subtotal));
        r.put("valorTotal", arredondar(valor));
        return r;
    }

    private List<Map<String, Object>> mapearVeiculos(List<Veiculo> veiculos) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Veiculo v : veiculos) {
            lista.add(veiculo(v));
        }
        return lista;
    }

    private List<Map<String, Object>> mapearClientes() {
        Map<Integer, List<Locacao>> porCliente = new HashMap<>();
        for (Locacao l : sistema.listarLocacoes("todas")) {
            porCliente.computeIfAbsent(l.getCliente().getId(), k -> new ArrayList<>()).add(l);
        }
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Cliente c : sistema.listarClientes()) {
            lista.add(cliente(c, porCliente.getOrDefault(c.getId(), List.of())));
        }
        return lista;
    }

    private static Map<String, Object> veiculo(Veiculo v) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("placa", v.getPlaca());
        m.put("tipo", v.getTipo());
        m.put("modelo", v.getModelo());
        m.put("valorDiaria", v.getValorDiaria());
        m.put("disponivel", v.isDisponivel());
        return m;
    }

    private static Map<String, Object> cliente(Cliente c, List<Locacao> locacoes) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("nome", c.getNome());
        m.put("cpf", c.getCpf());
        double gasto = 0;
        int ativas = 0;
        for (Locacao l : locacoes) {
            gasto += l.getValorTotal();
            if (l.isAtiva()) {
                ativas++;
            }
        }
        m.put("totalLocacoes", locacoes.size());
        m.put("locacoesAtivas", ativas);
        m.put("totalGasto", arredondar(gasto));
        return m;
    }

    private static Map<String, Object> locacao(Locacao l) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", l.getId());
        Map<String, Object> cliente = new LinkedHashMap<>();
        cliente.put("id", l.getCliente().getId());
        cliente.put("nome", l.getCliente().getNome());
        m.put("cliente", cliente);
        m.put("veiculo", veiculo(l.getVeiculo()));
        m.put("dias", l.getDias());
        m.put("valorTotal", arredondar(l.getValorTotal()));
        m.put("ativa", l.isAtiva());
        m.put("situacao", l.isAtiva() ? "Ativa" : "Encerrada");
        m.put("dataRetirada", data(l.getDataRetirada()));
        m.put("dataPrevistaDevolucao", data(l.getDataPrevistaDevolucao()));
        m.put("dataDevolucao", data(l.getDataDevolucao()));
        return m;
    }

    private static String data(LocalDateTime d) {
        return d == null ? null : d.withNano(0).toString();
    }

    private static double arredondar(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static Map<String, Object> erro(String mensagem) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("erro", mensagem);
        return m;
    }

    // ---------------- Leitura dos parâmetros ----------------

    private static String texto(Map<String, Object> corpo, String campo) {
        Object v = corpo.get(campo);
        return v == null ? null : String.valueOf(v);
    }

    private static int inteiro(Map<String, Object> corpo, String campo) throws RegraNegocioException {
        Object v = corpo.get(campo);
        if (v instanceof Number n) {
            if (n.doubleValue() != Math.rint(n.doubleValue())) {
                throw new RegraNegocioException("O campo " + campo + " deve ser um número inteiro.");
            }
            return n.intValue();
        }
        return converterInteiro(v == null ? null : v.toString(), campo);
    }

    private static int converterInteiro(String valor, String campo) throws RegraNegocioException {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException("Informe o campo " + campo + ".");
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Entrada inválida: \"" + valor + "\" não é um número inteiro.");
        }
    }

    private static double decimal(Map<String, Object> corpo, String campo) throws RegraNegocioException {
        Object v = corpo.get(campo);
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        if (v == null || v.toString().isBlank()) {
            throw new RegraNegocioException("Informe o campo " + campo + ".");
        }
        try {
            return Double.parseDouble(v.toString().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Entrada inválida: \"" + v + "\" não é um número.");
        }
    }

    private static Map<String, String> lerQuery(String query) {
        Map<String, String> mapa = new HashMap<>();
        if (query == null || query.isEmpty()) {
            return mapa;
        }
        for (String par : query.split("&")) {
            int i = par.indexOf('=');
            String chave = URLDecoder.decode(i < 0 ? par : par.substring(0, i), StandardCharsets.UTF_8);
            String valor = i < 0 ? "" : URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8);
            mapa.put(chave, valor);
        }
        return mapa;
    }

    private static String lerCorpo(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            return new String(in.readNBytes(1_000_000), StandardCharsets.UTF_8);
        }
    }

    private static void enviar(HttpExchange ex, int status, Object corpo) throws IOException {
        byte[] bytes = Json.escrever(corpo).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    // =====================================================================
    // Arquivos estáticos (pasta web/)
    // =====================================================================

    private void tratarArquivo(HttpExchange ex) throws IOException {
        String caminho = URLDecoder.decode(ex.getRequestURI().getPath(), StandardCharsets.UTF_8);
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }
        Path arquivo = PASTA_WEB.resolve(caminho.substring(1)).normalize();
        if (!arquivo.startsWith(PASTA_WEB) || !Files.isRegularFile(arquivo)) {
            byte[] msg = "404 - arquivo não encontrado".getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            ex.sendResponseHeaders(404, msg.length);
            try (OutputStream out = ex.getResponseBody()) {
                out.write(msg);
            }
            return;
        }
        byte[] bytes = Files.readAllBytes(arquivo);
        ex.getResponseHeaders().set("Content-Type", tipoConteudo(arquivo.getFileName().toString()));
        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String tipoConteudo(String nome) {
        if (nome.endsWith(".html")) return "text/html; charset=utf-8";
        if (nome.endsWith(".css")) return "text/css; charset=utf-8";
        if (nome.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (nome.endsWith(".svg")) return "image/svg+xml";
        if (nome.endsWith(".png")) return "image/png";
        if (nome.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }
}
