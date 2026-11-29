package simulacao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import banco.Agencia;
import banco.Banco;
import cliente.Cliente;
import cliente.GeradorDeClientes;
import conta.Conta;

/**
 * Avanca os meses do banco: a cada mes recebe clientes novos (opcional),
 * chama processarMes() em tudo que e ProcessavelMensalmente e guarda o resultado.
 *
 * So conhece a interface ProcessavelMensalmente: nao sabe se o item e uma
 * conta corrente, uma poupanca ou um emprestimo.
 */
public class Simulador {
    private static final int PERCENTUAL_PESSOA_FISICA = 80;
    private static final int DEPOSITO_MINIMO_PERCENTUAL = 10;
    private static final int DEPOSITO_MAXIMO_PERCENTUAL = 50;

    private final Supplier<List<ProcessavelMensalmente>> fonte;
    private final Banco banco;
    private final int clientesNovosPorMes;
    private final GeradorDeClientes gerador = new GeradorDeClientes();
    private final Random random = new Random();
    private final List<ResultadoMensal> historico = new ArrayList<>();

    /**
     * Simulador que so processa os itens, sem gerar clientes. 
     *
     * @param fonte consultada no inicio de cada mes, para incluir o que foi aberto no meio do caminho
     */
    public Simulador(Supplier<List<ProcessavelMensalmente>> fonte) {
        this(fonte, null, 0);
    }

    /**
     * Antes de processar cada mes, gera clientes novos, cadastra
     * no banco e abre uma conta para cada um numa agencia sorteada.
     */
    public Simulador(Supplier<List<ProcessavelMensalmente>> fonte, Banco banco, int clientesNovosPorMes) {
        if (fonte == null) {
            throw new IllegalArgumentException("Fonte dos itens nao informada");
        }
        if (clientesNovosPorMes < 0) {
            throw new IllegalArgumentException("Clientes novos por mes nao pode ser negativo");
        }
        if (clientesNovosPorMes > 0 && banco == null) {
            throw new IllegalArgumentException("Para gerar clientes novos e preciso informar o banco");
        }
        this.fonte = fonte;
        this.banco = banco;
        this.clientesNovosPorMes = clientesNovosPorMes;
    }

    /** Roda a quantidade de meses pedida e devolve so os resultados desta rodada. */
    public List<ResultadoMensal> simular(int meses) {
        if (meses < 1) {
            throw new IllegalArgumentException("Quantidade de meses deve ser pelo menos 1");
        }
        List<ResultadoMensal> rodada = new ArrayList<>();
        for (int i = 0; i < meses; i++) {
            rodada.add(avancarMes());
        }
        return Collections.unmodifiableList(rodada);
    }

    /** Avanca um mes e devolve o resultado dele, que tambem entra no historico. */
    public ResultadoMensal avancarMes() {
        int clientesNovos = receberClientesNovos();

        // Copia para o mes nao depender de alguem mexer na lista durante o processamento
        List<ProcessavelMensalmente> itens = List.copyOf(fonte.get());
        BigDecimal ganho = BigDecimal.ZERO;
        BigDecimal pago = BigDecimal.ZERO;
        for (ProcessavelMensalmente item : itens) {
            BigDecimal retorno = item.processarMes();
            if (retorno == null) {
                throw new IllegalStateException("processarMes() nao pode devolver null");
            }
            if (retorno.signum() > 0) {
                ganho = ganho.add(retorno);
            } else {
                pago = pago.add(retorno.negate());
            }
        }

        ResultadoMensal resultado = new ResultadoMensal(historico.size() + 1, ganho, pago,
                clientesNovos, itens.size());
        historico.add(resultado);
        return resultado;
    }

    private int receberClientesNovos() {
        if (clientesNovosPorMes == 0) {
            return 0;
        }
        List<Agencia> agencias = banco.getAgencias();
        if (agencias.isEmpty()) {
            throw new IllegalStateException("O banco precisa de pelo menos uma agencia para receber clientes novos");
        }
        for (int i = 0; i < clientesNovosPorMes; i++) {
            Cliente cliente = random.nextInt(100) < PERCENTUAL_PESSOA_FISICA
                    ? gerador.gerarPessoaFisica()
                    : gerador.gerarPessoaJuridica();
            banco.adicionarCliente(cliente);

            Agencia agencia = agencias.get(random.nextInt(agencias.size()));
            Conta conta = random.nextBoolean()
                    ? agencia.abrirContaCorrente(cliente)
                    : agencia.abrirContaPoupanca(cliente);
            conta.depositar(sortearDepositoInicial(cliente));
        }
        return clientesNovosPorMes;
    }

    private BigDecimal sortearDepositoInicial(Cliente cliente) {
        int percentual = DEPOSITO_MINIMO_PERCENTUAL
                + random.nextInt(DEPOSITO_MAXIMO_PERCENTUAL - DEPOSITO_MINIMO_PERCENTUAL + 1);
        BigDecimal deposito = cliente.getRendaMensal()
                .multiply(BigDecimal.valueOf(percentual))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);
        // Renda zero e permitida no Cliente; nesse caso deposita o minimo
        return deposito.signum() > 0 ? deposito : new BigDecimal("0.01");
    }

    /** Todos os meses ja simulados, do primeiro ao ultimo. Somente leitura. */
    public List<ResultadoMensal> getHistorico() {
        return Collections.unmodifiableList(historico);
    }

    public BigDecimal calcularTotalGanho() {
        return historico.stream().map(ResultadoMensal::getTotalGanho).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularTotalPago() {
        return historico.stream().map(ResultadoMensal::getTotalPago).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calcularLucroTotal() {
        return calcularTotalGanho().subtract(calcularTotalPago());
    }
}
