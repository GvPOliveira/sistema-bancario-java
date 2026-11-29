package app;

import banco.Banco;
import cliente.Cliente;
import cliente.PessoaFisica;
import cliente.PessoaJuridica;
import java.math.BigDecimal;
import java.util.Scanner;

public class MenuClientes {
    private final Scanner scanner;
    private final Banco banco;

    public MenuClientes(Scanner scanner, Banco banco) {
        this.scanner = scanner;
        this.banco = banco;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println("\n--- Clientes ---");
            System.out.println("1 - Cadastrar pessoa física");
            System.out.println("2 - Cadastrar pessoa jurídica");
            System.out.println("3 - Listar clientes");
            System.out.println("0 - Voltar");
            System.out.print("Opção: ");
            opcao = lerInteiro();

            switch (opcao) {
                case 1 -> cadastrar(false);
                case 2 -> cadastrar(true);
                case 3 -> listar();
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void cadastrar(boolean juridica) {
        try {
            System.out.print("Nome: ");
            String nome = scanner.nextLine();
            System.out.print(juridica ? "CNPJ: " : "CPF: ");
            String documento = scanner.nextLine();
            System.out.print("Renda mensal: ");
            BigDecimal renda = new BigDecimal(scanner.nextLine());
            System.out.print("Score: ");
            int score = Integer.parseInt(scanner.nextLine());

            Cliente cliente = juridica
                    ? new PessoaJuridica(nome, documento, renda, score)
                    : new PessoaFisica(nome, documento, renda, score);
            banco.adicionarCliente(cliente);
            System.out.println("\n>>> Cliente cadastrado com sucesso.");
        } catch (NumberFormatException e) {
            System.out.println("\n>>> Cliente NÃO cadastrado: renda e score devem ser números (ex.: 3500.00 e 700)");
        } catch (IllegalArgumentException e) {
            System.out.println("\n>>> Cliente NÃO cadastrado: " + e.getMessage());
        }
        aguardarEnter();
    }

    private void aguardarEnter() {
        System.out.print("Pressione Enter para continuar...");
        scanner.nextLine();
    }

    private void listar() {
        if (banco.getClientes().isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        for (Cliente c : banco.getClientes()) {
            System.out.println(c.getNome() + " | " + c.getDocumento()
                    + " | renda: " + c.getRendaMensal()
                    + " | score: " + c.getScoreCredito());
        }
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}