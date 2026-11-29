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

    /** Lanca excecao se o valor for invalido. */
    public void depositar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
    }

    /** Lanca excecao se o valor for invalido ou maior que o saldo disponivel. */
    public void sacar(BigDecimal valor) {
        validarValor(valor);
        if (valor.compareTo(consultarSaldoDisponivel()) > 0) {
            throw new IllegalStateException("Saldo insuficiente");
        }
        saldo = saldo.subtract(valor);
    }

    /** A ContaCorrente sobrescreve para somar o cheque especial. */
    public BigDecimal consultarSaldoDisponivel() {
        return saldo;
    }

    /** Usa sacar e depositar. */
    public void transferir(Conta destino, BigDecimal valor) {
        if (destino == null) {
            throw new IllegalArgumentException("Conta de destino nao informada");
        }
        if (destino == this) {
            throw new IllegalArgumentException("Nao e possivel transferir para a mesma conta");
        }
        validarValor(valor);
        // sacar falha antes de qualquer alteracao; depositar nao falha com valor ja validado
        sacar(valor);
        destino.depositar(valor);
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
    }

    /**
     * Soma o valor ao saldo sem passar pelas regras de saque. Use valor
     * negativo para debitar (ex.: tarifa). So as subclasses enxergam.
     */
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