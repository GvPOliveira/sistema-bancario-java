package app;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import banco.Agencia;
import banco.Banco;
import simulacao.ProcessavelMensalmente;
import simulacao.ResultadoMensal;
import simulacao.Simulador;

public class MenuSimulacao {
    private static final int CLIENTES_NOVOS_POR_MES = 3;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final String FORMATO_LINHA = "%4s | %14s | %14s | %14s | %8s | %6s%n";

    private final Scanner scanner;
    private final Banco banco;
    private final Simulador simulador;

    public MenuSimulacao(Scanner scanner, Banco banco) {
        this.scanner = scanner;
        this.banco = banco;
        // O mesmo simulador vive o programa todo, entao o historico acumula entre as rodadas
        this.simulador = new Simulador(this::listarProcessaveis, banco, CLIENTES_NOVOS_POR_MES);
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println("\n--- Simulação mensal ---");
            System.out.println("1 - Rodar meses");
            System.out.println("2 - Ver relatório completo");
            System.out.println("0 - Voltar");
            System.out.print("Opção: ");
            opcao = lerInteiro();

            switch (opcao) {
                case 1 -> executar(this::rodarMeses);
                case 2 -> executar(this::mostrarRelatorio);
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (NumberFormatException e) {
            System.out.println("\n>>> Informe um número inteiro (ex.: 12)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n>>> Simulação NÃO realizada: " + e.getMessage());
        }
        aguardarEnter();
    }

    private void rodarMeses() {
        System.out.print("Quantos meses rodar? ");
        int meses = Integer.parseInt(scanner.nextLine().trim());

        List<ResultadoMensal> rodada = simulador.simular(meses);

        System.out.println("\nA cada mês entram " + CLIENTES_NOVOS_POR_MES + " clientes novos, cada um com uma conta.");
        imprimirTabela(rodada);
        BigDecimal ganho = BigDecimal.ZERO;
        BigDecimal pago = BigDecimal.ZERO;
        for (ResultadoMensal r : rodada) {
            ganho = ganho.add(r.getTotalGanho());
            pago = pago.add(r.getTotalPago());
        }
        imprimirTotal("Total desta rodada", ganho, pago);
    }

    private void mostrarRelatorio() {
        List<ResultadoMensal> historico = simulador.getHistorico();
        if (historico.isEmpty()) {
            System.out.println("Nenhum mês simulado ainda. Use a opção 1.");
            return;
        }
        System.out.println("\n=== Relatório de " + historico.size() + " mês(es) ===");
        imprimirTabela(historico);
        imprimirTotal("Total geral", simulador.calcularTotalGanho(), simulador.calcularTotalPago());
        System.out.println("Clientes no banco: " + banco.getClientes().size()
                + " | itens processados no último mês: " + historico.get(historico.size() - 1).getItensProcessados());
    }

    private void imprimirTabela(List<ResultadoMensal> resultados) {
        System.out.printf(FORMATO_LINHA, "Mês", "Ganho", "Pago", "Lucro", "Clientes", "Itens");
        for (ResultadoMensal r : resultados) {
            System.out.printf(FORMATO_LINHA, r.getMes(), dinheiro(r.getTotalGanho()), dinheiro(r.getTotalPago()),
                    dinheiro(r.getLucro()), r.getClientesNovos(), r.getItensProcessados());
        }
    }

    private void imprimirTotal(String rotulo, BigDecimal ganho, BigDecimal pago) {
        System.out.println(rotulo + ": ganho " + dinheiro(ganho) + " | pago " + dinheiro(pago)
                + " | lucro " + dinheiro(ganho.subtract(pago)));
    }

    private String dinheiro(BigDecimal valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    // Junta as contas de todas as agencias e os emprestimos. Quando o Banco ganhar
    // um metodo proprio para isso, basta trocar this::listarProcessaveis por ele.
    private List<ProcessavelMensalmente> listarProcessaveis() {
        List<ProcessavelMensalmente> itens = new ArrayList<>();
        for (Agencia agencia : banco.getAgencias()) {
            itens.addAll(agencia.getContas());
        }
        itens.addAll(banco.getEmprestimos());
        return itens;
    }

    private void aguardarEnter() {
        System.out.print("Pressione Enter para continuar...");
        scanner.nextLine();
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
