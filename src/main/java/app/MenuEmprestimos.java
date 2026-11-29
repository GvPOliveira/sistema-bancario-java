package app;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import banco.Agencia;
import banco.Banco;
import cliente.Cliente;
import conta.Conta;
import emprestimo.Emprestimo;

public class MenuEmprestimos {
    private final Scanner scanner;
    private final Banco banco;

    public MenuEmprestimos(Scanner scanner, Banco banco) {
        this.scanner = scanner;
        this.banco = banco;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println("\n--- Empréstimos ---");
            System.out.println("1 - Pedir empréstimo");
            System.out.println("2 - Listar empréstimos de um cliente");
            System.out.println("0 - Voltar");
            System.out.print("Opção: ");
            opcao = lerInteiro();

            switch (opcao) {
                case 1 -> executar(this::pedirEmprestimo);
                case 2 -> executar(this::listarDoCliente);
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (NumberFormatException e) {
            System.out.println("\n>>> Informe um número válido (ex.: 5000.00)");
        } catch (IllegalArgumentException e) {
            System.out.println("\n>>> " + e.getMessage());
        }
        aguardarEnter();
    }

    private void aguardarEnter() {
        System.out.print("Pressione Enter para continuar...");
        scanner.nextLine();
    }

    private void pedirEmprestimo() {
        Conta conta = lerConta();
        System.out.print("Valor do empréstimo: ");
        BigDecimal valor = new BigDecimal(scanner.nextLine().trim());
        System.out.print("Número de parcelas: ");
        int parcelas = Integer.parseInt(scanner.nextLine().trim());

        Emprestimo emprestimo = banco.concederEmprestimo(conta, valor, parcelas);
        System.out.println("\n>>> Empréstimo aprovado! Parcela: " + emprestimo.getValorParcela()
                + " | Saldo da conta: " + conta.getSaldo());
    }

    private void listarDoCliente() {
        List<Cliente> clientes = banco.getClientes();
        for (int i = 0; i < clientes.size(); i++) {
            System.out.println((i + 1) + " - " + clientes.get(i).getNome());
        }
        System.out.print("Cliente: ");
        int indice = Integer.parseInt(scanner.nextLine().trim());
        if (indice < 1 || indice > clientes.size()) {
            throw new IllegalArgumentException("Cliente inválido");
        }

        List<Emprestimo> emprestimos = banco.buscarEmprestimosDoCliente(clientes.get(indice - 1));
        if (emprestimos.isEmpty()) {
            System.out.println("Esse cliente não tem empréstimos.");
        }
        for (Emprestimo e : emprestimos) {
            String situacao = e.estaInadimplente() ? "inadimplente" : e.estaQuitado() ? "quitado" : "em dia";
            System.out.println("Valor: " + e.getValor()
                    + " | parcela: " + e.getValorParcela()
                    + " | pagas: " + e.getParcelasPagas() + "/" + e.getParcelas()
                    + " | " + situacao);
        }
    }

    private Conta lerConta() {
        System.out.print("Número da conta: ");
        int numero = Integer.parseInt(scanner.nextLine().trim());
        for (Agencia agencia : banco.getAgencias()) {
            Optional<Conta> conta = agencia.buscarConta(numero);
            if (conta.isPresent()) {
                return conta.get();
            }
        }
        throw new IllegalArgumentException("Conta não encontrada");
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}