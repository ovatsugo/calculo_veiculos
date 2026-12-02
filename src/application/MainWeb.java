package application;

import exceptions.RegraNegocioException;
import persistence.ConexaoBanco;
import services.SistemaLocadora;
import web.ServidorWeb;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.Scanner;

/**
 * Ponto de entrada dos bônus: banco de dados (H2/JDBC) + interface gráfica web.
 * Execute a partir da pasta raiz do projeto com lib/h2-2.3.232.jar no classpath.
 * O menu de console original continua disponível em application.Main.
 */
public class MainWeb {
    private static final int PORTA_PADRAO = 8080;

    public static void main(String[] args) {
        int porta = PORTA_PADRAO;
        if (args.length > 0) {
            try {
                porta = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Porta inválida \"" + args[0] + "\"; usando " + PORTA_PADRAO + ".");
            }
        }

        try (ConexaoBanco banco = new ConexaoBanco()) {
            SistemaLocadora sistema = new SistemaLocadora(banco);
            ServidorWeb servidor = new ServidorWeb(sistema, porta);
            servidor.iniciar();

            String endereco = "http://localhost:" + porta;
            System.out.println("==============================================");
            System.out.println(" Locadora — interface gráfica em execução");
            System.out.println(" Acesse: " + endereco);
            System.out.println(" Banco:  " + ConexaoBanco.URL_PADRAO);
            System.out.println(" Pressione ENTER para encerrar.");
            System.out.println("==============================================");
            abrirNavegador(endereco);

            try (Scanner sc = new Scanner(System.in)) {
                if (sc.hasNextLine()) {
                    sc.nextLine();
                } else {
                    // sem console (ex.: execução em segundo plano): mantém o servidor ativo
                    Thread.currentThread().join();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            servidor.parar();
            System.out.println("Servidor encerrado. Dados salvos no banco.");
        } catch (RegraNegocioException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Não foi possível iniciar o servidor na porta " + porta + ": " + e.getMessage());
        }
    }

    private static void abrirNavegador(String endereco) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(endereco));
            }
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            System.out.println("Abra o endereço acima no navegador.");
        }
    }
}
