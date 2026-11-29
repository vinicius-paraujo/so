package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Not Recently Used: classifica as páginas pelos bits R e M e remove uma da menor classe.
//   classe 0: R = 0, M = 0    classe 1: R = 0, M = 1
//   classe 2: R = 1, M = 0    classe 3: R = 1, M = 1
// Os bits R e M são ligados pelo laço comum; aqui só se zera o R periodicamente.
public class NRU implements AlgoritmoSubstituicao {

    private static final int PERIODO_ZERAGEM = 4;

    @Override
    public String nome() {
        return "NRU";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        return Escolha.menor(frames, NRU::classe);
    }

    // Após a 4ª, 8ª, 12ª... referência, o R de todas as páginas volta a 0,
    // inclusive o da página carregada ou acessada nessa referência.
    @Override
    public void aposReferencia(Frame[] frames, int instante) {
        if (zeraNoInstante(instante)) {
            for (Frame frame : frames) {
                frame.zeraBitR();
            }
        }
    }

    public static boolean zeraNoInstante(int instante) {
        return instante % PERIODO_ZERAGEM == 0;
    }

    static int classe(Frame frame) {
        return classe(frame.bitR(), frame.bitM());
    }

    public static int classe(boolean bitR, boolean bitM) {
        return 2 * (bitR ? 1 : 0) + (bitM ? 1 : 0);
    }
}
