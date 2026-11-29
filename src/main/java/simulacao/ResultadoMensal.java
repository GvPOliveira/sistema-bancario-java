package simulacao;

import java.math.BigDecimal;

/**
 * Resultado financeiro de um mes da simulacao, do ponto de vista do banco.
 * Imutavel: depois de criado, entra no historico e nao muda mais.
 */
public class ResultadoMensal {
    private final int mes;
    private final BigDecimal totalGanho;
    private final BigDecimal totalPago;
    private final int clientesNovos;
    private final int itensProcessados;

    public ResultadoMensal(int mes, BigDecimal totalGanho, BigDecimal totalPago,
            int clientesNovos, int itensProcessados) {
        if (mes < 1) {
            throw new IllegalArgumentException("Mes deve ser pelo menos 1");
        }
        if (totalGanho == null || totalGanho.signum() < 0) {
            throw new IllegalArgumentException("Total ganho nao pode ser nulo nem negativo");
        }
        if (totalPago == null || totalPago.signum() < 0) {
            throw new IllegalArgumentException("Total pago nao pode ser nulo nem negativo");
        }
        this.mes = mes;
        this.totalGanho = totalGanho;
        this.totalPago = totalPago;
        this.clientesNovos = clientesNovos;
        this.itensProcessados = itensProcessados;
    }

    public int getMes() {
        return mes;
    }

    public BigDecimal getTotalGanho() {
        return totalGanho;
    }

    public BigDecimal getTotalPago() {
        return totalPago;
    }

    public BigDecimal getLucro() {
        return totalGanho.subtract(totalPago);
    }

    public int getClientesNovos() {
        return clientesNovos;
    }

    public int getItensProcessados() {
        return itensProcessados;
    }
}
