package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Referencia;

import java.util.List;

public final class Algoritmos {

    private Algoritmos() {
    }

    // nome: valor de --algo. As referências são necessárias ao Ótimo, que consulta o futuro.
    public static AlgoritmoSubstituicao cria(String nome, List<Referencia> referencias) {
        return switch (nome) {
            case "fifo" -> new FIFO();
            case "lru" -> new LRU();
            case "opt" -> new Otimo(referencias);
            case "clock" -> new Clock();
            case "nru" -> new NRU();
            case "lfu", "mfu" ->
                    throw new UnsupportedOperationException("Algoritmo ainda não implementado: " + nome);
            default -> throw new IllegalArgumentException("Algoritmo desconhecido: " + nome);
        };
    }
}
