package br.ufc.so.paginacao.nucleo;

import java.util.List;

// O que aconteceu numa referência.
//   frame: índice do frame acessado (acerto) ou que recebeu a página (falta)
//   antes / depois: estado de todos os frames no início e no fim da referência
//   paginaRemovida: null quando não houve evicção
//   ponteiroAntes / ponteiroDepois: posição do ponteiro do Clock; null nos demais algoritmos
public record Passo(int numero, Referencia referencia, boolean acerto, int frame,
                    List<EstadoFrame> antes, List<EstadoFrame> depois,
                    Integer paginaRemovida, boolean escreveuEmDisco,
                    Integer ponteiroAntes, Integer ponteiroDepois) {

    // Página de cada frame após a referência (null = frame vazio).
    public List<Integer> framesDepois() {
        return depois.stream().map(EstadoFrame::pagina).toList();
    }
}
