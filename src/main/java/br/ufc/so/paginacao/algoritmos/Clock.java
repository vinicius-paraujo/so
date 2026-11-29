package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Segunda Chance com fila circular: o vetor de frames é percorrido em círculo por um ponteiro.
// Página com R = 1 ganha uma segunda chance (R vira 0 e o ponteiro segue); a primeira com R = 0 sai.
// Não há empate: a vítima é sempre a primeira encontrada a partir do ponteiro.
public class Clock implements AlgoritmoSubstituicao {

    // Começa no frame 0 e só se move durante evicções; cargas em frames livres e acertos não o movem.
    private int ponteiro = 0;

    @Override
    public String nome() {
        return "CLOCK";
    }

    @Override
    public int escolheVitima(Frame[] frames, int instante) {
        // Termina em no máximo uma volta: os R = 1 encontrados são zerados pelo caminho
        while (frames[ponteiro].bitR()) {
            frames[ponteiro].zeraBitR();
            ponteiro = proximo(ponteiro, frames.length);
        }
        int vitima = ponteiro;
        // A página nova ocupa o frame da vítima e o ponteiro passa para o seguinte
        ponteiro = proximo(ponteiro, frames.length);
        return vitima;
    }

    @Override
    public Integer ponteiro() {
        return ponteiro;
    }

    private static int proximo(int indice, int numeroFrames) {
        return (indice + 1) % numeroFrames;
    }
}
