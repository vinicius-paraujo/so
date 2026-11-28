package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

import java.util.function.ToIntFunction;

// Escolha da vítima por um critério numérico, com o desempate comum a todos os algoritmos:
// entre os frames empatados, sai a página carregada há mais tempo (menor cargaEm).
final class Escolha {

    private Escolha() {
    }

    static int menor(Frame[] frames, ToIntFunction<Frame> criterio) {
        int vitima = 0;
        for (int i = 1; i < frames.length; i++) {
            int comparacao = Integer.compare(criterio.applyAsInt(frames[i]), criterio.applyAsInt(frames[vitima]));
            if (comparacao < 0 || (comparacao == 0 && carregadaAntes(frames[i], frames[vitima]))) {
                vitima = i;
            }
        }
        return vitima;
    }

    static int maior(Frame[] frames, ToIntFunction<Frame> criterio) {
        int vitima = 0;
        for (int i = 1; i < frames.length; i++) {
            int comparacao = Integer.compare(criterio.applyAsInt(frames[i]), criterio.applyAsInt(frames[vitima]));
            if (comparacao > 0 || (comparacao == 0 && carregadaAntes(frames[i], frames[vitima]))) {
                vitima = i;
            }
        }
        return vitima;
    }

    private static boolean carregadaAntes(Frame a, Frame b) {
        return a.cargaEm() < b.cargaEm();
    }
}
