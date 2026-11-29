package banco;

import cliente.Cliente;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Banco {
    private final String nome;
    private final List<Agencia> agencias = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public Banco(String nome) {
        this.nome = nome;
    }

    public void adicionarAgencia(Agencia agencia) {
        agencias.add(agencia);
    }

    public void adicionarCliente(Cliente cliente) {
        clientes.add(cliente);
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
}
