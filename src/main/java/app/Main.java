package app;

import java.util.Scanner;

import banco.Agencia;
import banco.Banco;

public class Main {
    public static void main(String[] args) {
        Banco banco = new Banco("Banco POO");
        banco.adicionarAgencia(new Agencia(1));
        Scanner scanner = new Scanner(System.in);
        MenuClientes menuClientes = new MenuClientes(scanner, banco);
        MenuContas menuContas = new MenuContas(scanner, banco);
        MenuEmprestimos menuEmprestimos = new MenuEmprestimos(scanner, banco);

        System.out.println("Bem-vindo ao " + banco.getNome());

        int opcao;
        do {
            System.out.println("\n=== Menu principal ===");
            System.out.println("1 - Clientes");
            System.out.println("2 - Contas");
            System.out.println("3 - Empréstimos");
            System.out.println("4 - Simulação mensal");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            opcao = lerInteiro(scanner);

            switch (opcao) {
                case 1 -> menuClientes.exibir();
                // Quem implementar a sua parte troca o emBreve() pela chamada do próprio menu
                case 2 -> menuContas.exibir();
                case 3 -> menuEmprestimos.exibir();
                case 4 -> emBreve("Simulação mensal");
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida");
            }
        } while (opcao != 0);

        scanner.close();
    }

    private static void emBreve(String modulo) {
        System.out.println(modulo + ": em desenvolvimento.");
    }

    private static int lerInteiro(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}