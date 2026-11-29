package banco;

import cliente.Cliente;
import emprestimo.Emprestimo;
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

    public void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimos.add(emprestimo);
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