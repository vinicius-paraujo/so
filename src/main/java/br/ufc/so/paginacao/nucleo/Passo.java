package br.ufc.so.paginacao.nucleo;

import java.util.List;

// framesDepois: página de cada frame após a referência (null = frame vazio);
// paginaRemovida é null quando não houve evicção.
public record Passo(int numero, Referencia referencia, boolean acerto, List<Integer> framesDepois,
                    Integer paginaRemovida, boolean escreveuEmDisco) {
}
