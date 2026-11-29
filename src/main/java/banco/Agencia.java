package banco;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import cliente.Cliente;
import conta.Conta;
import conta.ContaCorrente;
import conta.ContaPoupanca;

public class Agencia {
    private final int numero;
    private final List<Conta> contas = new ArrayList<>();
    private int sequencia = 0;

    public Agencia(int numero) {
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public List<Conta> getContas() {
        return Collections.unmodifiableList(contas);
    }

    public ContaCorrente abrirContaCorrente(Cliente titular) {
        ContaCorrente conta = new ContaCorrente(proximoNumero(), titular);
        contas.add(conta);
        return conta;
    }

    public ContaPoupanca abrirContaPoupanca(Cliente titular) {
        ContaPoupanca conta = new ContaPoupanca(proximoNumero(), titular);
        contas.add(conta);
        return conta;
    }

    public Optional<Conta> buscarConta(int numeroConta) {
        return contas.stream().filter(c -> c.getNumero() == numeroConta).findFirst();
    }

    public List<Conta> buscarContasDoCliente(Cliente cliente) {
        return contas.stream().filter(c -> c.getTitular() == cliente).toList();
    }

    // Numero unico entre agencias: agencia + sequencia (ex.: agencia 1, 1a conta = 10001)
    private int proximoNumero() {
        sequencia++;
        return numero * 10000 + sequencia;
    }
}