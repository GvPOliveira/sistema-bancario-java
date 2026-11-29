package conta;

import java.math.BigDecimal;
import java.math.RoundingMode;

import cliente.Cliente;

public class ContaPoupanca extends Conta {
    /** Rendimento de 0,5% ao mes. */
    public static final BigDecimal TAXA_RENDIMENTO_MENSAL = new BigDecimal("0.005");

    public ContaPoupanca(int numero, Cliente titular) {
        super(numero, titular);
    }

    /** Credita o rendimento ao cliente e devolve o valor negativo (o banco pagou). */
    @Override
    public BigDecimal processarMes() {
        if (getSaldo().signum() <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal rendimento = getSaldo().multiply(TAXA_RENDIMENTO_MENSAL).setScale(2, RoundingMode.HALF_EVEN);
        ajustarSaldo(rendimento);
        return rendimento.negate();
    }
}