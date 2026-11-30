package br.ufc.so.alocacao.visual;

import java.util.OptionalInt;

// Intervalo da reprodução automática digitado pelo usuário, em segundos, com vírgula ou ponto decimal.
public final class Intervalo {
    private static final double MAXIMO_EM_SEGUNDOS = 3600;

    private Intervalo() {
    }

    // Vazio quando o texto não é um número de segundos maior que zero.
    public static OptionalInt emMilissegundos(String texto) {
        try {
            double segundos = Double.parseDouble(texto.strip().replace(',', '.'));
            if (!(segundos > 0) || segundos > MAXIMO_EM_SEGUNDOS) {
                return OptionalInt.empty();
            }
            return OptionalInt.of((int) Math.max(1, Math.round(segundos * 1000)));
        } catch (NumberFormatException erro) {
            return OptionalInt.empty();
        }
    }
}
