package banco;

import cliente.Cliente;
import conta.Conta;
import emprestimo.Emprestimo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Banco {
    private final String nome;
    private final List<Agencia> agencias = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public Banco(String nome) {
        this.nome = nome;
    }

    public void adicionarAgencia(Agencia agencia) {
        agencias.add(agencia);
    }

    public void adicionarCliente(Cliente cliente) {
        clientes.add(cliente);
    }

    /** Analisa, deposita e registra o emprestimo numa chamada so, para nenhuma divida ficar sem cobranca. */
    public Emprestimo concederEmprestimo(Conta conta, BigDecimal valor, int parcelas) {
        Emprestimo emprestimo = new Emprestimo(conta, valor, parcelas, calcularDivida(conta.getTitular()));
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    /** Soma o que o cliente ainda deve nos emprestimos nao quitados (inclusive os inadimplentes). */
    public BigDecimal calcularDivida(Cliente cliente) {
        return buscarEmprestimosDoCliente(cliente).stream()
                .filter(e -> !e.estaQuitado())
                .map(Emprestimo::getValorRestante)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getNome() {
        return nome;
    }

    public List<Agencia> getAgencias() {
        return Collections.unmodifiableList(agencias);
    }

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Emprestimo> getEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    public List<Emprestimo> buscarEmprestimosDoCliente(Cliente cliente) {
        return emprestimos.stream().filter(e -> e.getCliente() == cliente).toList();
    }
}