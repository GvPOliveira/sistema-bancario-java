package cliente;

import java.math.BigDecimal;
import java.util.Random;

public class GeradorDeClientes {
    private static final String[] NOMES = {
            "Ana Lima", "Bruno Souza", "Carla Mendes", "Diego Rocha", "Elisa Santos"
    };

    private final Random random = new Random();

    public PessoaFisica gerarPessoaFisica() {
        String nome = NOMES[random.nextInt(NOMES.length)];
        String cpf = Documentos.gerarCpf(random);
        BigDecimal renda = BigDecimal.valueOf(1500 + random.nextInt(18500)).setScale(2);
        int score = random.nextInt(1001);
        return new PessoaFisica(nome, cpf, renda, score);
    }

    public PessoaJuridica gerarPessoaJuridica() {
        String nome = "Empresa " + (char) ('A' + random.nextInt(26));
        String cnpj = Documentos.gerarCnpj(random);
        BigDecimal renda = BigDecimal.valueOf(10000 + random.nextInt(490000)).setScale(2);
        int score = random.nextInt(1001);
        return new PessoaJuridica(nome, cnpj, renda, score);
    }
}