package br.ufc.so.paginacao.nucleo;

import java.util.List;

// framesFinais: página de cada frame no fim da simulação (null = frame vazio).
public record Resultado(String algoritmo, int numeroFrames, int referencias, int faltasDePagina,
                        int eviccoes, int escritasEmDisco, List<Integer> framesFinais,
                        List<Passo> passos) {
}
