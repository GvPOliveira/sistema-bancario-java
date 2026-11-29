package cliente;

import java.util.Random;

final class Documentos {
    private static final int[] PESOS_CPF_1  = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CPF_2  = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_CNPJ_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private Documentos() {}

    static boolean ehCpfValido(String doc) {
        return ehValido(doc, PESOS_CPF_1, PESOS_CPF_2);
    }

    static boolean ehCnpjValido(String doc) {
        return ehValido(doc, PESOS_CNPJ_1, PESOS_CNPJ_2);
    }

    static String gerarCpf(Random r) {
        return gerar(PESOS_CPF_1, PESOS_CPF_2, r);
    }

    static String gerarCnpj(Random r) {
        return gerar(PESOS_CNPJ_1, PESOS_CNPJ_2, r);
    }

    private static boolean ehValido(String doc, int[] p1, int[] p2) {
        if (doc == null) {
            return false;
        }
        String d = doc.replaceAll("\\D", "");
        if (d.length() != p1.length + 2 || d.chars().distinct().count() == 1) {
            return false;
        }
        return d.equals(completar(d.substring(0, p1.length), p1, p2));
    }

    private static String gerar(int[] p1, int[] p2, Random r) {
        String doc;
        do {
            String base = "";
            for (int i = 0; i < p1.length; i++) {
                base += r.nextInt(10);
            }
            doc = completar(base, p1, p2);
        } while (doc.chars().distinct().count() == 1);
        return doc;
    }

    // Acrescenta os dois dígitos verificadores
    private static String completar(String base, int[] p1, int[] p2) {
        String c = base + calcularDigito(base, p1);
        return c + calcularDigito(c, p2);
    }

    private static int calcularDigito(String s, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (s.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}