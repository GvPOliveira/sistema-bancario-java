package conta;

import java.math.BigDecimal;

import cliente.Cliente;
import simulacao.ProcessavelMensalmente;

public abstract class Conta implements ProcessavelMensalmente {
    private final int numero;
    private final Cliente titular;
    private BigDecimal saldo = BigDecimal.ZERO;

    protected Conta(int numero, Cliente titular) {
        this.numero = numero;
        this.titular = titular;
    }

    public void depositar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
    }

    public void sacar(BigDecimal valor) {
        validarValor(valor);
        if (valor.compareTo(consultarSaldoDisponivel()) > 0) {
            throw new IllegalStateException("Saldo insuficiente");
        }
        saldo = saldo.subtract(valor);
    }

    public BigDecimal consultarSaldoDisponivel() {
        return saldo;
    }

    public void transferir(Conta destino, BigDecimal valor) {
        if (destino == null) {
            throw new IllegalArgumentException("Conta de destino nao informada");
        }
        if (destino == this) {
            throw new IllegalArgumentException("Nao e possivel transferir para a mesma conta");
        }
        validarValor(valor);
        sacar(valor);
        destino.depositar(valor);
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
    }


    protected void ajustarSaldo(BigDecimal valor) {
        saldo = saldo.add(valor);
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getTitular() {
        return titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }
}