package cliente;

import java.math.BigDecimal;

public class PessoaJuridica extends Cliente {
    public PessoaJuridica(String nome, String documento, BigDecimal rendaMensal, int scoreCredito) {
        super(nome, documento, rendaMensal, scoreCredito);
        validarDocumento();
    }

    @Override
    public void validarDocumento() {
        if (!Documentos.ehCnpjValido(getDocumento())) {
            throw new IllegalArgumentException("CNPJ inválido");
        }
    }
}