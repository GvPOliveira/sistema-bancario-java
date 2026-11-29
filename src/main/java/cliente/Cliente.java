package cliente;

import java.math.BigDecimal;

public abstract class Cliente {
    private final String nome;
    private final String documento;
    private BigDecimal rendaMensal;
    private int scoreCredito;

    protected Cliente(String nome, String documento, BigDecimal rendaMensal, int scoreCredito) {
        validarRenda(rendaMensal);
        validarScore(scoreCredito);
        this.nome = nome;
        this.documento = documento;
        this.rendaMensal = rendaMensal;
        this.scoreCredito = scoreCredito;
    }

    /**
     * Valida o documento do cliente (CPF ou CNPJ, conforme a subclasse).
     * Lanca excecao se o documento for invalido.
     */
    public abstract void validarDocumento();

    private void validarRenda(BigDecimal renda) {
        if (renda == null || renda.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Renda mensal nao pode ser nula nem negativa");
        }
    }

    private void validarScore(int score) {
        if (score < 0 || score > 1000) {
            throw new IllegalArgumentException("Score de credito deve estar entre 0 e 1000");
        }
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public BigDecimal getRendaMensal() {
        return rendaMensal;
    }

    public void setRendaMensal(BigDecimal rendaMensal) {
        validarRenda(rendaMensal);
        this.rendaMensal = rendaMensal;
    }

    public int getScoreCredito() {
        return scoreCredito;
    }

    public void setScoreCredito(int scoreCredito) {
        validarScore(scoreCredito);
        this.scoreCredito = scoreCredito;
    }
}
