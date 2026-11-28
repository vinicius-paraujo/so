package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static br.ufc.so.paginacao.nucleo.FramesDeTeste.carregado;
import static org.junit.jupiter.api.Assertions.assertEquals;

// Desempate comum: entre frames empatados no critério, sai a página carregada há mais tempo.
class EscolhaTest {

    private final Frame a = carregado(10, 5);
    private final Frame b = carregado(20, 2);
    private final Frame c = carregado(30, 3);
    private final Frame[] frames = {a, b, c};

    @Test
    void menorSemEmpate() {
        Map<Frame, Integer> criterio = Map.of(a, 3, b, 2, c, 1);

        assertEquals(2, Escolha.menor(frames, criterio::get));
    }

    @Test
    void menorComEmpateEscolheACargaMaisAntiga() {
        // a e b empatam; b foi carregada antes, embora esteja num frame de índice maior que a
        Map<Frame, Integer> criterio = Map.of(a, 1, b, 1, c, 2);

        assertEquals(1, Escolha.menor(frames, criterio::get));
    }

    @Test
    void maiorSemEmpate() {
        Map<Frame, Integer> criterio = Map.of(a, 1, b, 2, c, 3);

        assertEquals(2, Escolha.maior(frames, criterio::get));
    }

    @Test
    void maiorComEmpateEscolheACargaMaisAntiga() {
        Map<Frame, Integer> criterio = Map.of(a, 7, b, 1, c, 7);

        assertEquals(2, Escolha.maior(frames, criterio::get));
    }

    @Test
    void empateTotalEscolheACargaMaisAntiga() {
        assertEquals(1, Escolha.menor(frames, frame -> 0));
        assertEquals(1, Escolha.maior(frames, frame -> 0));
    }
}
