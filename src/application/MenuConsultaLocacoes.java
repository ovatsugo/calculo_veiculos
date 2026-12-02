package application;

import java.util.Scanner;

import exceptions.RegraNegocioException;
import services.ConsultaLocacoes;


public class MenuConsultaLocacoes {
    private final ConsultaLocacoes consultaLocacoes;
    private final Scanner scanner;

    public MenuConsultaLocacoes(ConsultaLocacoes consultaLocacoes, Scanner scanner) throws RegraNegocioException {
        if (consultaLocacoes == null || scanner == null) {
            throw new RegraNegocioException("O menu precisa da consulta de locações e do leitor de entrada.");
        }
        this.consultaLocacoes = consultaLocacoes;
        this.scanner = scanner;
    }

    public void exibir() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println();
            System.out.println("=== Consulta de locações ===");
            System.out.println("1 - Todas as locações");
            System.out.println("2 - Locações ativas");
            System.out.println("3 - Locações encerradas");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            try {
                int opcao = Integer.parseInt(scanner.nextLine().trim());
                switch (opcao) {
                    case 1:
                        System.out.println(consultaLocacoes.gerarRelatorioLocacoes());
                        break;
                    case 2:
                        System.out.println(consultaLocacoes.gerarRelatorioAtivas());
                        break;
                    case 3:
                        System.out.println(consultaLocacoes.gerarRelatorioEncerradas());
                        break;
                    case 0:
                        voltar = true;
                        break;
                    default:
                        throw new RegraNegocioException("Opção inválida: escolha um número de 0 a 3.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite apenas o número da opção.");
            } catch (RegraNegocioException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}