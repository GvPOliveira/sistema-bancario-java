package app;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import banco.Agencia;
import banco.Banco;
import cliente.Cliente;
import conta.Conta;

public class MenuContas {
    private final Scanner scanner;
    private final Banco banco;

    public MenuContas(Scanner scanner, Banco banco) {
        this.scanner = scanner;
        this.banco = banco;
    }

    public void exibir() {
        int opcao;
        do {
            System.out.println("\n--- Contas ---");
            System.out.println("1 - Abrir conta");
            System.out.println("2 - Depositar");
            System.out.println("3 - Sacar");
            System.out.println("4 - Transferir");
            System.out.println("5 - Ver saldo");
            System.out.println("0 - Voltar");
            System.out.print("Opção: ");
            opcao = lerInteiro();

            switch (opcao) {
                case 1 -> executar(this::abrirConta);
                case 2 -> executar(this::depositar);
                case 3 -> executar(this::sacar);
                case 4 -> executar(this::transferir);
                case 5 -> executar(this::verSaldo);
                case 0 -> System.out.println("Voltando...");
                default -> System.out.println("Opção inválida");
            }
        } while (opcao != 0);
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (NumberFormatException e) {
            System.out.println("\n>>> Operação NÃO realizada: informe um número válido (ex.: 150.00)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n>>> Operação NÃO realizada: " + e.getMessage());
        }
        aguardarEnter();
    }

    private void abrirConta() {
        if (banco.getAgencias().isEmpty()) {
            throw new IllegalStateException("Nenhuma agência cadastrada");
        }
        List<Cliente> clientes = banco.getClientes();
        if (clientes.isEmpty()) {
            throw new IllegalStateException("Cadastre um cliente antes de abrir uma conta");
        }
        Agencia agencia = banco.getAgencias().get(0);
        if (banco.getAgencias().size() > 1) {
            System.out.print("Número da agência: ");
            int numeroAgencia = Integer.parseInt(scanner.nextLine().trim());
            agencia = banco.getAgencias().stream()
                    .filter(a -> a.getNumero() == numeroAgencia)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Agência não encontrada"));
        }

        for (int i = 0; i < clientes.size(); i++) {
            System.out.println((i + 1) + " - " + clientes.get(i).getNome() + " | " + clientes.get(i).getDocumento());
        }
        System.out.print("Cliente: ");
        int indice = Integer.parseInt(scanner.nextLine().trim());
        if (indice < 1 || indice > clientes.size()) {
            throw new IllegalArgumentException("Cliente inválido");
        }
        Cliente titular = clientes.get(indice - 1);

        System.out.print("Tipo (1 - Corrente, 2 - Poupança): ");
        String tipo = scanner.nextLine().trim();
        Conta conta;
        if (tipo.equals("1")) {
            conta = agencia.abrirContaCorrente(titular);
        } else if (tipo.equals("2")) {
            conta = agencia.abrirContaPoupanca(titular);
        } else {
            throw new IllegalArgumentException("Tipo de conta inválido");
        }
        System.out.println("\n>>> Conta " + conta.getNumero() + " aberta para " + titular.getNome() + ".");
    }

    private void depositar() {
        Conta conta = lerConta("Número da conta: ");
        BigDecimal valor = lerValor("Valor do depósito: ");
        conta.depositar(valor);
        System.out.println("\n>>> Depósito realizado. Saldo: " + conta.getSaldo());
    }

    private void sacar() {
        Conta conta = lerConta("Número da conta: ");
        BigDecimal valor = lerValor("Valor do saque: ");
        conta.sacar(valor);
        System.out.println("\n>>> Saque realizado. Saldo: " + conta.getSaldo());
    }

    private void transferir() {
        Conta origem = lerConta("Conta de origem: ");
        Conta destino = lerConta("Conta de destino: ");
        BigDecimal valor = lerValor("Valor da transferência: ");
        origem.transferir(destino, valor);
        System.out.println("\n>>> Transferência realizada. Saldo da origem: " + origem.getSaldo());
    }

    private void verSaldo() {
        Conta conta = lerConta("Número da conta: ");
        System.out.println("Titular: " + conta.getTitular().getNome());
        System.out.println("Saldo: " + conta.getSaldo());
        System.out.println("Disponível para saque: " + conta.consultarSaldoDisponivel());
    }

    private Conta lerConta(String rotulo) {
        System.out.print(rotulo);
        int numero = Integer.parseInt(scanner.nextLine().trim());
        for (Agencia agencia : banco.getAgencias()) {
            Optional<Conta> conta = agencia.buscarConta(numero);
            if (conta.isPresent()) {
                return conta.get();
            }
        }
        throw new IllegalArgumentException("Conta não encontrada");
    }

    private BigDecimal lerValor(String rotulo) {
        System.out.print(rotulo);
        return new BigDecimal(scanner.nextLine().trim());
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