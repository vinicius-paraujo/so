package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Remove a página residente há mais tempo. Como cada carga ocorre numa referência diferente,
// não há empate possível.
public class FIFO implements AlgoritmoSubstituicao {

    @Override
    public String nome() {
        return "FIFO";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        int vitima = 0;
        for (int i = 1; i < frames.length; i++) {
            if (frames[i].cargaEm() < frames[vitima].cargaEm()) {
                vitima = i;
            }
        }
        return vitima;
    }
}
