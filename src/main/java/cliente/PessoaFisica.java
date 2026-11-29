package cliente;

import java.math.BigDecimal;

public class PessoaFisica extends Cliente {
    public PessoaFisica(String nome, String documento, BigDecimal rendaMensal, int scoreCredito) {
        super(nome, documento, rendaMensal, scoreCredito);
        validarDocumento();
    }

    @Override
    public void validarDocumento() {
        if (!Documentos.ehCpfValido(getDocumento())) {
            throw new IllegalArgumentException("CPF inválido");
        }
    }
}