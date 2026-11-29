package emprestimo;

import java.math.BigDecimal;
import java.math.RoundingMode;

import cliente.Cliente;
import conta.Conta;
import simulacao.ProcessavelMensalmente;

public class Emprestimo implements ProcessavelMensalmente {
    /** Juros de 2% do valor emprestado, cobrados em cada parcela. */
    public static final BigDecimal TAXA_JUROS = new BigDecimal("0.02");
    public static final int SCORE_MINIMO = 500;
    /** A divida total do cliente (pedido novo + o que ainda deve) pode ser no maximo 5 vezes a renda mensal. */
    public static final BigDecimal MULTIPLO_RENDA = new BigDecimal("5");

    private final Conta conta;
    private final BigDecimal valor;
    private final int parcelas;
    private final BigDecimal amortizacao;
    private final BigDecimal juros;
    private int parcelasPagas = 0;
    private boolean inadimplente = false;

    /**
     * Analisa o pedido e, se aprovado, deposita o valor na conta.
     * Use Banco.concederEmprestimo, que calcula a dividaAtual e registra o emprestimo.
     * Lanca IllegalArgumentException se o pedido for invalido ou negado.
     */
    public Emprestimo(Conta conta, BigDecimal valor, int parcelas, BigDecimal dividaAtual) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor deve ser maior que zero");
        }
        if (parcelas < 1) {
            throw new IllegalArgumentException("Numero de parcelas deve ser pelo menos 1");
        }

        Cliente cliente = conta.getTitular();
        if (cliente.getScoreCredito() < SCORE_MINIMO) {
            throw new IllegalArgumentException("Emprestimo negado: score abaixo de " + SCORE_MINIMO);
        }
        BigDecimal limite = cliente.getRendaMensal().multiply(MULTIPLO_RENDA);
        if (valor.add(dividaAtual).compareTo(limite) > 0) {
            throw new IllegalArgumentException("Emprestimo negado: divida total passaria de 5 vezes a renda"
                    + " (ja deve " + dividaAtual + ", limite " + limite + ")");
        }

        this.conta = conta;
        this.valor = valor;
        this.parcelas = parcelas;
        this.amortizacao = valor.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.HALF_EVEN);
        this.juros = valor.multiply(TAXA_JUROS).setScale(2, RoundingMode.HALF_EVEN);

        conta.depositar(valor);
    }

    /**
     * Cobra a parcela na conta e devolve os juros (ganho do banco).
     * Sem saldo, fica inadimplente e devolve o que faltava pagar, negativo (prejuizo).
     */
    @Override
    public BigDecimal processarMes() {
        if (inadimplente || estaQuitado()) {
            return BigDecimal.ZERO;
        }
        try {
            conta.sacar(getValorParcela());
        } catch (IllegalStateException e) {
            inadimplente = true;
            return getValorRestante().negate();
        }
        parcelasPagas++;
        return juros;
    }

    public boolean estaQuitado() {
        return parcelasPagas == parcelas;
    }

    public boolean estaInadimplente() {
        return inadimplente;
    }

    /** Valor da proxima parcela. A ultima absorve a sobra do arredondamento. */
    public BigDecimal getValorParcela() {
        return getAmortizacaoDaParcela().add(juros);
    }

    private BigDecimal getAmortizacaoDaParcela() {
        boolean ultimaParcela = parcelasPagas == parcelas - 1;
        return ultimaParcela ? getValorRestante() : amortizacao;
    }

    /** Parte do valor emprestado que ainda nao voltou para o banco. */
    public BigDecimal getValorRestante() {
        if (estaQuitado()) {
            return BigDecimal.ZERO;
        }
        return valor.subtract(amortizacao.multiply(BigDecimal.valueOf(parcelasPagas)));
    }

    public Conta getConta() {
        return conta;
    }

    public Cliente getCliente() {
        return conta.getTitular();
    }

    public BigDecimal getValor() {
        return valor;
    }

    public int getParcelas() {
        return parcelas;
    }

    public int getParcelasPagas() {
        return parcelasPagas;
    }
}