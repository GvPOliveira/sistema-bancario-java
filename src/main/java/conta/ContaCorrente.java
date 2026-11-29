package conta;

import java.math.BigDecimal;

import cliente.Cliente;

public class ContaCorrente extends Conta {
    public static final BigDecimal TARIFA_MENSAL = new BigDecimal("15.00");
    public static final BigDecimal LIMITE_PADRAO = new BigDecimal("1000.00");

    private final BigDecimal limiteChequeEspecial;

    public ContaCorrente(int numero, Cliente titular) {
        this(numero, titular, LIMITE_PADRAO);
    }

    public ContaCorrente(int numero, Cliente titular, BigDecimal limiteChequeEspecial) {
        super(numero, titular);
        if (limiteChequeEspecial == null || limiteChequeEspecial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Limite do cheque especial nao pode ser nulo nem negativo");
        }
        this.limiteChequeEspecial = limiteChequeEspecial;
    }

    @Override
    public BigDecimal consultarSaldoDisponivel() {
        return getSaldo().add(limiteChequeEspecial);
    }

    /** Cobra a tarifa mensal e devolve o valor como ganho do banco. So cobra se o saldo disponivel cobrir; senao retorna 0. */
    @Override
    public BigDecimal processarMes() {
        if (consultarSaldoDisponivel().compareTo(TARIFA_MENSAL) < 0) {
            return BigDecimal.ZERO;
        }
        ajustarSaldo(TARIFA_MENSAL.negate());
        return TARIFA_MENSAL;
    }

    public BigDecimal getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }
}