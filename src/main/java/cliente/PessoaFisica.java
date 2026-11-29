package cliente;

import java.math.BigDecimal;

public class PessoaFisica extends Cliente {
    public PessoaFisica(String nome, String documento, BigDecimal rendaMensal, int scoreCredito) {
        super(nome, documento, rendaMensal, scoreCredito);
    }

    @Override
    public void validarDocumento() {
        if (!Documentos.cpfValido(getDocumento())) {
            throw new IllegalArgumentException("CPF inválido");
        }
    }
}